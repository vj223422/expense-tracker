package com.expensetracker.app.data.repository

import android.database.sqlite.SQLiteException
import com.expensetracker.app.core.util.endEpochDay
import com.expensetracker.app.core.util.startEpochDay
import com.expensetracker.app.data.entity.ExpenseEntity
import com.expensetracker.app.data.entity.BillPaymentEntity
import com.expensetracker.app.data.entity.OVERALL_BUDGET_KEY
import com.expensetracker.app.data.local.dao.BudgetLimitDao
import com.expensetracker.app.data.local.dao.BillDao
import com.expensetracker.app.data.local.dao.ExpenseDao
import com.expensetracker.app.data.local.dao.FuelLogDao
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.notification.AlertTier
import com.expensetracker.app.data.notification.LimitAlert
import com.expensetracker.app.data.notification.LimitAlertEvaluator
import com.expensetracker.app.data.notification.NotificationHelper
import com.expensetracker.app.data.prefs.AppPreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class ExpenseRepositoryImpl(private val expenseDao: ExpenseDao, private val budgetLimitDao: BudgetLimitDao, private val notificationHelper: NotificationHelper, private val appPreferences: AppPreferences, private val fuelLogDao: FuelLogDao, private val billDao: BillDao, private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO) : ExpenseRepository {
    override fun observeAllExpenses(profileId: Long): Flow<List<Expense>> = expenseDao.observeAll(profileId).map { it.map(ExpenseEntity::toDomain) }
    override fun observeExpensesForMonth(profileId: Long, yearMonth: YearMonth): Flow<List<Expense>> = expenseDao.observeBetween(profileId, yearMonth.startEpochDay, yearMonth.endEpochDay).map { it.map(ExpenseEntity::toDomain) }
    override fun observeExpensesForBudgetPeriod(profileId: Long, yearMonth: YearMonth): Flow<List<Expense>> = expenseDao.observeBudgetPeriod(profileId, yearMonth.toString()).map { it.map(ExpenseEntity::toDomain) }
    override fun observeCategoryTotals(profileId: Long, yearMonth: YearMonth): Flow<Map<ExpenseCategory, Long>> = expenseDao.observeCategoryTotalsForBudget(profileId, yearMonth.toString()).map { totals -> totals.associate { it.category to it.totalMinor } }
    override fun observeMonthlyTotal(profileId: Long, yearMonth: YearMonth): Flow<Long> = observeCategoryTotals(profileId, yearMonth).map { it.values.sum() }
    override fun observeIncomeTotal(profileId: Long, yearMonth: YearMonth): Flow<Long> = expenseDao.observeIncomeTotalForBudget(profileId, yearMonth.toString())

    override suspend fun addExpense(profileId: Long, amountMinor: Long, category: ExpenseCategory, note: String, date: LocalDate, isIncome: Boolean): AddExpenseResult = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val activeBudgetMonth = appPreferences.getActiveBudgetMonth(profileId) ?: YearMonth.from(date).toString()
        val activeCycleStart = appPreferences.getActiveBudgetCycleStart(profileId) ?: 0L
        val budgetMonth = if (activeCycleStart > 0L && now >= activeCycleStart) activeBudgetMonth else YearMonth.from(date).toString()
        val cycleStart = if (activeCycleStart > 0L && now >= activeCycleStart) activeCycleStart else 0L
        val expenseId = try {
            expenseDao.insert(ExpenseEntity(profileId = profileId, amountMinor = amountMinor, category = category, note = note, isIncome = isIncome, budgetMonth = budgetMonth, budgetCycleStartEpochMillis = cycleStart, epochDay = date.toEpochDay(), createdAtEpochMillis = now))
        } catch (_: SQLiteException) { return@withContext AddExpenseResult.Error("Couldn't save transaction — local storage error.") }
        if (isIncome) {
            appPreferences.setLastNotifiedTier("${profileId}_${budgetMonth}_$OVERALL_BUDGET_KEY", AlertTier.NONE.ordinal)
            return@withContext AddExpenseResult.Success(emptyList(), expenseId)
        }

        // Amount is the primary match: a single unpaid bill with this exact amount
        // is settled even when the SMS merchant text differs from the bill label.
        // If multiple unpaid bills share the amount, require a unique name + amount
        // match. Name-only matches are never considered.
        try {
            val billMonth = YearMonth.from(date).toString()
            val amountMatches = billDao.findUnpaidExactAmount(profileId, billMonth, amountMinor)
            val matchedBillId = when {
                amountMatches.size == 1 -> amountMatches.single()
                amountMatches.size > 1 -> {
                    val merchantTokens = billMatchTokens(note)
                    val namedMatches = amountMatches.filter { billId ->
                        val bill = billDao.getBill(billId)
                        bill != null && billMatchTokens(bill.name).any(merchantTokens::contains)
                    }
                    namedMatches.singleOrNull()
                }
                else -> null
            }
            if (matchedBillId != null) {
                billDao.markPaid(BillPaymentEntity(matchedBillId, billMonth, now, expenseId))
            }
        } catch (_: SQLiteException) { /* Keep saving the expense even if bill matching fails. */ }

        val alerts = try { evaluateAndNotify(profileId, budgetMonth, category) } catch (_: SQLiteException) { emptyList() }
        AddExpenseResult.Success(alerts, expenseId)
    }

    /**
     * Token-based name comparison is only a tie-breaker between bills that already
     * matched the transaction amount. Generic billing words are ignored so labels
     * such as "Netflix subscription" can match an SMS merchant "NETFLIX".
     */
    private fun billMatchTokens(value: String): Set<String> {
        val ignored = setOf("the", "a", "an", "bill", "payment", "paid", "subscription", "monthly", "autopay", "auto", "debit", "debited", "to", "from", "ref", "sms", "upi")
        return Regex("[a-z0-9]+")
            .findAll(value.lowercase())
            .map { it.value }
            .filter { it.length >= 3 && it !in ignored }
            .toSet()
    }

    override suspend fun getExpenseById(id: Long, profileId: Long): Expense? = withContext(ioDispatcher) { expenseDao.getById(id, profileId)?.toDomain() }
    override suspend fun updateExpense(expense: Expense): AddExpenseResult = withContext(ioDispatcher) {
        try { expenseDao.update(expense.toEntity()) } catch (_: SQLiteException) { return@withContext AddExpenseResult.Error("Couldn't update expense — local storage error.") }
        if (expense.isIncome) return@withContext AddExpenseResult.Success(emptyList())
        val budgetMonth = expense.budgetMonth.ifBlank { YearMonth.from(expense.date).toString() }
        val alerts = try { evaluateAndNotify(expense.profileId, budgetMonth, expense.category) } catch (_: SQLiteException) { emptyList() }
        AddExpenseResult.Success(alerts)
    }
    override suspend fun deleteExpense(expense: Expense) = withContext(ioDispatcher) {
        expenseDao.delete(expense.toEntity())
        fuelLogDao.deleteByExpenseId(expense.id)
    }
    override suspend fun restoreExpense(expense: Expense): AddExpenseResult = withContext(ioDispatcher) {
        try { expenseDao.insert(expense.toEntity()) } catch (_: SQLiteException) { return@withContext AddExpenseResult.Error("Couldn't restore transaction — local storage error.") }
        if (expense.isIncome) return@withContext AddExpenseResult.Success(emptyList())
        val budgetMonth = expense.budgetMonth.ifBlank { YearMonth.from(expense.date).toString() }
        val alerts = try { evaluateAndNotify(expense.profileId, budgetMonth, expense.category) } catch (_: SQLiteException) { emptyList() }
        AddExpenseResult.Success(alerts)
    }

    /** Starts a salary-to-salary cycle at the exact time the income was recorded. */
    override suspend fun startBudgetCycle(profileId: Long, incomeExpenseId: Long): Boolean = withContext(ioDispatcher) {
        val income = expenseDao.getById(incomeExpenseId, profileId) ?: return@withContext false
        if (!income.isIncome) return@withContext false
        val cycleStart = income.createdAtEpochMillis
        val cycleLabel = YearMonth.from(LocalDate.ofEpochDay(income.epochDay)).plusMonths(1).toString()
        val previousCycleLabel = YearMonth.parse(cycleLabel).minusMonths(1).toString()
        val previousActiveCycle = appPreferences.getActiveBudgetMonth(profileId)
        try {
            if (previousActiveCycle != null) {
                val previousBase = appPreferences.getCycleBaseBudget(profileId, previousCycleLabel) ?: (budgetLimitDao.getByKey(profileId, OVERALL_BUDGET_KEY)?.limitMinor ?: 0L)
                val previousCarryForward = appPreferences.getCarryForward(profileId, previousCycleLabel)
                val previousIncome = expenseDao.getIncomeTotalForBudget(profileId, previousCycleLabel)
                val previousSpent = expenseDao.getOverallTotalForBudget(profileId, previousCycleLabel)
                // Carry the actual uncommitted purse forward, not just the original
                // budget: include any amount carried into the previous cycle and
                // release only money that was not spent or reserved for unpaid bills.
                val previousPaidBillIds = billDao.observeBillSpends(profileId, previousCycleLabel)
                    .first().mapTo(mutableSetOf()) { it.billId }
                val previousReservedBills = billDao.observeBills(profileId).first()
                    .filter { it.active && it.id !in previousPaidBillIds }
                    .sumOf { it.amountMinor }
                val carryForward = (
                    previousBase + previousCarryForward + previousIncome -
                        previousSpent - previousReservedBills
                    ).coerceAtLeast(0L)
                appPreferences.setCarryForward(profileId, cycleLabel, carryForward)
                appPreferences.setCycleBaseBudget(profileId, cycleLabel, 0L)
            } else {
                val initialBase = budgetLimitDao.getByKey(profileId, OVERALL_BUDGET_KEY)?.limitMinor ?: 0L
                appPreferences.setCycleBaseBudget(profileId, cycleLabel, initialBase)
                appPreferences.setCarryForward(profileId, cycleLabel, 0L)
            }
            expenseDao.update(income.copy(budgetMonth = cycleLabel, budgetCycleStartEpochMillis = cycleStart))
            expenseDao.assignExpensesToBudgetFrom(profileId, cycleStart, cycleLabel, cycleStart)
            appPreferences.setActiveBudgetMonth(profileId, cycleLabel)
            appPreferences.setActiveBudgetCycleStart(profileId, cycleStart)
            true
        } catch (_: SQLiteException) { false }
    }

    private suspend fun evaluateAndNotify(profileId: Long, budgetMonth: String, changedCategory: ExpenseCategory): List<LimitAlert> {
        val alerts = mutableListOf<LimitAlert>()
        val periodPrefix = "${profileId}_$budgetMonth"
        budgetLimitDao.getByKey(profileId, changedCategory.name)?.let { limit ->
            maybeAlert(profileId, "${periodPrefix}_${changedCategory.name}", changedCategory, expenseDao.getCategoryTotalForBudget(profileId, changedCategory, budgetMonth), limit.limitMinor)?.let(alerts::add)
        }
        budgetLimitDao.getByKey(profileId, OVERALL_BUDGET_KEY)?.let { limit ->
            val spentMinor = expenseDao.getOverallTotalForBudget(profileId, budgetMonth)
            val incomeMinor = expenseDao.getIncomeTotalForBudget(profileId, budgetMonth)
            val carryForwardMinor = appPreferences.getCarryForward(profileId, budgetMonth)
            val effectiveLimitMinor = limit.limitMinor + incomeMinor + carryForwardMinor
            maybeAlert(profileId, "${periodPrefix}_$OVERALL_BUDGET_KEY", null, spentMinor, effectiveLimitMinor)?.let(alerts::add)
        }
        return alerts
    }
    private suspend fun maybeAlert(profileId: Long, periodKey: String, category: ExpenseCategory?, spentMinor: Long, limitMinor: Long): LimitAlert? {
        val tier = LimitAlertEvaluator.tierFor(spentMinor, limitMinor)
        if (tier == AlertTier.NONE) return null
        val previousTier = appPreferences.getLastNotifiedTier(periodKey)
        val shouldNotify = tier == AlertTier.CRITICAL || tier.ordinal > previousTier
        if (!shouldNotify) return null
        if (tier.ordinal > previousTier) appPreferences.setLastNotifiedTier(periodKey, tier.ordinal)
        val alert = LimitAlert(profileId, category, tier, spentMinor, limitMinor)
        notificationHelper.notify(alert)
        return alert
    }
}
