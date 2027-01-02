package com.expensetracker.app.feature.dashboard

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.local.dao.BillDao
import com.expensetracker.app.data.local.dao.BillSpend
import com.expensetracker.app.data.entity.RecurringBillEntity
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.buildMonthlySummary
import com.expensetracker.app.data.notification.toSnackbarMessage
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.repository.AddExpenseResult
import com.expensetracker.app.data.repository.BudgetRepository
import com.expensetracker.app.data.repository.BudgetSaveResult
import com.expensetracker.app.data.repository.ExpenseRepository
import com.expensetracker.app.data.repository.ProfileRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
    private val profileRepository: ProfileRepository,
    private val appPreferences: AppPreferences,
    private val billDao: BillDao,
) : ViewModel(), DashboardActions {
    private val _effects = Channel<DashboardEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()
    private val _showBudgetEditor = MutableStateFlow(false)
    val showBudgetEditor: StateFlow<Boolean> = _showBudgetEditor
    private val selectedMonth = MutableStateFlow<YearMonth?>(null)
    private val selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<DashboardUiState> = profileRepository.observeActiveProfileId()
        .filterNotNull()
        .flatMapLatest { profileId ->
            combine(appPreferences.activeBudgetMonth(profileId), selectedMonth) { storedMonth, selected ->
                val defaultMonth = storedMonth?.let { runCatching { YearMonth.parse(it) }.getOrNull() } ?: YearMonth.now()
                profileId to (selected ?: defaultMonth) to storedMonth
            }
        }
        .flatMapLatest { (selection, activeBudgetMonth) ->
            val profileId = selection.first
            val displayedMonth = selection.second
            combine(
                combine(
                    combine(
                        expenseRepository.observeCategoryTotals(profileId, displayedMonth),
                        budgetRepository.observeLimits(profileId),
                        expenseRepository.observeIncomeTotal(profileId, displayedMonth),
                        expenseRepository.observeExpensesForBudgetPeriod(profileId, displayedMonth),
                    ) { totals, limits, incomeTotal, budgetExpenses ->
                        MonthlyDashboardData(totals, limits, incomeTotal, budgetExpenses)
                    },
                    billDao.observeBillSpends(profileId, displayedMonth.toString()),
                    billDao.observeBills(profileId),
                ) { monthly, billSpends, bills ->
                    monthly.copy(billSpends = billSpends, bills = bills)
                },
                expenseRepository.observeExpensesForMonth(profileId, displayedMonth),
                expenseRepository.observeAllExpenses(profileId),
                selectedDate,
                billDao.observeMatchedExpenseIds(profileId, displayedMonth.toString()),
            ) { monthly, calendarExpenses, allExpenses, selected, matchedBillExpenseIds ->
                val totals = monthly.totals
                val limits = monthly.limits
                val incomeTotal = monthly.incomeTotal
                val selectedDay = if ((selected.year == displayedMonth.year && selected.monthValue == displayedMonth.monthValue)) selected else {
                    displayedMonth.atDay(selected.dayOfMonth.coerceAtMost(displayedMonth.lengthOfMonth()))
                }
                val cycleMonth = displayedMonth.toString()
                val isActiveCycle = activeBudgetMonth == cycleMonth
                val isConfiguredForMonth = appPreferences.isBudgetMonthConfigured(profileId, cycleMonth)
                val storedCycleBudget = appPreferences.getCycleBaseBudget(profileId, cycleMonth)
                val legacyMonthlyBudget = limits.firstOrNull { it.category == null }?.limitMinor
                val baseBudget = when {
                    // A zero/uninitialized cycle value must not hide a previously saved
                    // monthly budget in Room. Prefer the positive legacy value during migration.
                    isConfiguredForMonth && (storedCycleBudget ?: 0L) <= 0L ->
                        legacyMonthlyBudget?.takeIf { it > 0L } ?: 0L
                    isConfiguredForMonth -> storedCycleBudget ?: 0L
                    isActiveCycle ->
                        storedCycleBudget?.takeIf { it > 0L }
                            ?: legacyMonthlyBudget?.takeIf { it > 0L }
                            ?: 0L
                    else -> 0L
                }
                var carryForward = appPreferences.getCarryForward(profileId, cycleMonth)
                // Walk forward from the earliest recorded budget month so rollover
                // also works when the user opens a later month without visiting each
                // intermediate month first.
                if (carryForward == 0L) {
                    val previousMonth = displayedMonth.minusMonths(1)
                    val earliestRecordedMonth = allExpenses
                        .mapNotNull { runCatching { YearMonth.parse(it.budgetMonth) }.getOrNull() }
                        .minOrNull() ?: previousMonth
                    var monthCursor = earliestRecordedMonth
                    var priorRemaining = 0L
                    while (!monthCursor.isAfter(previousMonth)) {
                        val monthLabel = monthCursor.toString()
                        val savedCarry = appPreferences.getCarryForward(profileId, monthLabel)
                        val monthBaseStored = appPreferences.getCycleBaseBudget(profileId, monthLabel)
                        val monthConfigured = appPreferences.isBudgetMonthConfigured(profileId, monthLabel)
                        val monthBase = when {
                            monthConfigured -> monthBaseStored ?: 0L
                            activeBudgetMonth == monthLabel ->
                                monthBaseStored?.takeIf { it > 0L }
                                    ?: limits.firstOrNull { it.category == null }?.limitMinor?.takeIf { it > 0L }
                                    ?: 0L
                            else -> monthBaseStored ?: 0L
                        }
                        val monthCarry = if (savedCarry != 0L) savedCarry else priorRemaining
                        val monthExpenses = allExpenses.filter { it.budgetMonth == monthLabel }
                        val monthIncome = monthExpenses.filter { it.isIncome }.sumOf { it.amountMinor }
                        val monthMatchedBillIds = billDao.observeMatchedExpenseIds(profileId, monthLabel).first().toSet()
                        val monthBillSpends = billDao.observeBillSpends(profileId, monthLabel).first()
                        val monthPaidBillIds = monthBillSpends.mapTo(mutableSetOf()) { it.billId }
                        val activeBills = billDao.observeBills(profileId).first()
                        val monthVariableSpent = monthExpenses
                            .filter { !it.isIncome && it.id !in monthMatchedBillIds }
                            .sumOf { it.amountMinor }
                        val monthBillSpent = monthBillSpends.sumOf { it.paidAmountMinor }
                        val monthReservedBills = activeBills
                            .filter { it.active && it.id !in monthPaidBillIds }
                            .sumOf { it.amountMinor }
                        priorRemaining = monthBase + monthCarry + monthIncome -
                            monthVariableSpent - monthBillSpent - monthReservedBills
                        val nextMonth = monthCursor.plusMonths(1)
                        if (nextMonth == displayedMonth && savedCarry == 0L && priorRemaining != 0L) {
                            appPreferences.setCarryForward(profileId, cycleMonth, priorRemaining)
                        }
                        monthCursor = nextMonth
                    }
                    if (carryForward == 0L) carryForward = priorRemaining
                }
                val cycleLimits = limits.filter { it.category != null } + com.expensetracker.app.data.model.BudgetLimit(null, baseBudget)
                val summary = buildMonthlySummary(totals, cycleLimits)
                val matchedBillIds = matchedBillExpenseIds.toSet()
                // Salary-cycle variable spending is sourced from budgetMonth, not a calendar-month window.
                // Linked bill transactions are excluded here and added exactly once from bill settlement records.
                val variableCycleExpenses = monthly.budgetExpenses.filter { !it.isIncome && it.id !in matchedBillIds }
                val variableSpentMinor = variableCycleExpenses.sumOf { it.amountMinor }
                val billPaidMinor = monthly.billSpends.sumOf { it.paidAmountMinor }
                val paidBillIds = monthly.billSpends.mapTo(mutableSetOf()) { it.billId }
                // Only unpaid bills remain reserved. Paid bills are already included in
                // actual spending through their linked transaction and must not be deducted twice.
                val reservedBillsMinor = monthly.bills
                    .filter { it.id !in paidBillIds }
                    .sumOf { it.amountMinor }
                val effectiveBalanceMinor = baseBudget + incomeTotal + carryForward
                val totalSpentMinor = variableSpentMinor + billPaidMinor
                // Balance is funds remaining after actual spending; Left deducts pending bill reservations.
                val balanceAfterSpentMinor = effectiveBalanceMinor - totalSpentMinor
                val purseMinor = balanceAfterSpentMinor - reservedBillsMinor
                fun billPaymentDate(spend: BillSpend): LocalDate =
                    Instant.ofEpochMilli(spend.paidAtEpochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                val selectedDayBillPaid = monthly.billSpends
                    .filter { billPaymentDate(it) == selectedDay }
                    .sumOf { it.paidAmountMinor }
                val billPaidThroughSelectedDay = monthly.billSpends
                    .filter { !billPaymentDate(it).isAfter(selectedDay) }
                    .sumOf { it.paidAmountMinor }
                val calendarVariableExpenses = calendarExpenses.filter {
                    !it.isIncome && it.id !in matchedBillIds
                }
                DashboardUiState(
                    yearMonth = displayedMonth,
                    // Spent is actual paid bills plus all other expenses in this salary cycle.
                    totalSpentMinor = totalSpentMinor,
                    totalIncomeMinor = incomeTotal,
                    overallLimitMinor = baseBudget,
                    carryForwardMinor = carryForward,
                    reservedBillsMinor = reservedBillsMinor,
                    billPaidMinor = billPaidMinor,
                    variableSpentMinor = variableSpentMinor,
                    purseMinor = purseMinor,
                    categorySpends = summary.categorySpends.filter { it.spentMinor > 0 }.sortedByDescending { it.spentMinor },
                    // Show both outgoing and incoming transactions together, newest first.
                    // Use the exact transaction timestamp as the secondary sort key.
                    recentExpenses = calendarExpenses
                        .sortedByDescending { it.createdAtEpochMillis }
                        .take(5),
                    selectedDate = selectedDay,
                    selectedDaySpentMinor = calendarVariableExpenses.filter { it.date == selectedDay }.sumOf { it.amountMinor } + selectedDayBillPaid,
                    // Cycle-to-date actual outflow includes paid bills plus non-bill expenses.
                    spentThroughSelectedDateMinor = variableCycleExpenses.filter { !it.date.isAfter(selectedDay) }.sumOf { it.amountMinor } + billPaidThroughSelectedDay,
                    // Retained for older consumers; the home screen now uses the canonical purseMinor value.
                    purseSpentMinor = variableSpentMinor,
                    selectedDayExpenses = calendarExpenses.filter { it.date == selectedDay }
                        .sortedByDescending { it.createdAtEpochMillis },
                    allTimeSpentMinor = allExpenses.filterNot { it.isIncome }.sumOf { it.amountMinor },
                    allTimeIncomeMinor = allExpenses.filter { it.isIncome }.sumOf { it.amountMinor },
                    daysWithTransactions = calendarExpenses.filter { !it.isIncome && it.id !in matchedBillIds }.map { it.date }.toSet(),
                    isLoading = false,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    override fun onPreviousMonth() { selectedMonth.value = (selectedMonth.value ?: YearMonth.now()).minusMonths(1) }
    override fun onNextMonth() { selectedMonth.value = (selectedMonth.value ?: YearMonth.now()).plusMonths(1) }
    fun onSelectDate(date: LocalDate) { selectedMonth.value = YearMonth.from(date); selectedDate.value = date }

    fun onRemainingClick() { _showBudgetEditor.value = true }
    fun onDismissBudgetEditor() { _showBudgetEditor.value = false }
    fun onSaveBudget(effectiveBudgetMinor: Long) {
        if (effectiveBudgetMinor <= 0L) return
        viewModelScope.launch {
            val profileId = profileRepository.observeActiveProfileId().filterNotNull().first()
            val month = selectedMonth.value
                ?: appPreferences.getActiveBudgetMonth(profileId)?.let { runCatching { YearMonth.parse(it) }.getOrNull() }
                ?: YearMonth.now()
            val incomeMinor = expenseRepository.observeIncomeTotal(profileId, month).first()
            val carryForwardMinor = appPreferences.getCarryForward(profileId, month.toString())
            val baseBudgetMinor = effectiveBudgetMinor.coerceAtLeast(0L)
            // Persist the source-of-truth value before updating the Room flow.
            // The dashboard recomputes when observeLimits emits; writing preferences
            // afterwards could leave that recomputation reading the previous budget.
            appPreferences.setCycleBaseBudget(profileId, month.toString(), baseBudgetMinor)
            appPreferences.markBudgetMonthConfigured(profileId, month.toString())
            when (val result = budgetRepository.setLimit(profileId, null, baseBudgetMinor)) {
                is BudgetSaveResult.Success -> {
                    _showBudgetEditor.value = false
                    _effects.send(DashboardEffect.ShowMessage("Opening balance updated"))
                }
                is BudgetSaveResult.Error -> _effects.send(DashboardEffect.ShowError(result.message))
            }
        }
    }
    fun onClearBudget() {
        viewModelScope.launch {
            val profileId = profileRepository.observeActiveProfileId().filterNotNull().first()
            when (val result = budgetRepository.clearLimit(profileId, null)) {
                is BudgetSaveResult.Success -> { appPreferences.clearCycleBaseBudget(profileId, selectedMonth.value?.toString() ?: appPreferences.getActiveBudgetMonth(profileId) ?: YearMonth.now().toString()); _showBudgetEditor.value = false }
                is BudgetSaveResult.Error -> _effects.send(DashboardEffect.ShowError(result.message))
            }
        }
    }
    override suspend fun onDeleteExpense(expense: Expense): Boolean = viewModelScope.async {
        try { expenseRepository.deleteExpense(expense); _effects.send(DashboardEffect.ShowUndoDelete(expense)); true }
        catch (_: SQLiteException) { _effects.send(DashboardEffect.ShowError("Couldn't delete \"${expense.displayLabel}\" — local storage error.")); false }
    }.await()
    override fun onUndoDelete(expense: Expense) {
        viewModelScope.launch {
            when (val result = expenseRepository.restoreExpense(expense)) {
                is AddExpenseResult.Success -> result.newAlerts.firstOrNull()?.let { _effects.send(DashboardEffect.ShowMessage(it.toSnackbarMessage())) }
                is AddExpenseResult.Error -> _effects.send(DashboardEffect.ShowError("Couldn't restore \"${expense.displayLabel}\": ${result.message}"))
            }
        }
    }
    private val Expense.displayLabel: String get() = note.ifBlank { category.displayName }

    private data class MonthlyDashboardData(
        val totals: Map<com.expensetracker.app.data.model.ExpenseCategory, Long>,
        val limits: List<com.expensetracker.app.data.model.BudgetLimit>,
        val incomeTotal: Long,
        val budgetExpenses: List<Expense> = emptyList(),
        val billSpends: List<BillSpend> = emptyList(),
        val bills: List<RecurringBillEntity> = emptyList(),
    )
}
