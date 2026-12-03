package com.expensetracker.app.feature.budgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.repository.BudgetRepository
import com.expensetracker.app.data.repository.ExpenseRepository
import com.expensetracker.app.data.repository.ProfileRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModel(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
    private val profileRepository: ProfileRepository,
    private val appPreferences: AppPreferences,
) : ViewModel(), BudgetsActions {
    private val editingTarget = MutableStateFlow<EditTarget?>(null)
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val activeProfileId = profileRepository.observeActiveProfileId().filterNotNull()
    private val _effects = Channel<BudgetsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val uiState: StateFlow<BudgetsUiState> = activeProfileId.flatMapLatest { profileId ->
        combine(
            expenseRepository.observeCategoryTotals(profileId, selectedMonth.value),
            selectedMonth,
        ) { totals, month ->
            val spent = totals.sumOf { it.totalMinor }
            val configured = appPreferences.isBudgetMonthConfigured(profileId, month.toString())
            val storedBudget = appPreferences.getCycleBaseBudget(profileId, month.toString())
            val fallback = if (!configured) {
                budgetRepository.observeLimits(profileId).first().firstOrNull { it.category == null }?.limitMinor
            } else null
            val limit = storedBudget ?: fallback
            BudgetsUiState(
                selectedMonth = month,
                overallLimitMinor = limit,
                overallSpentMinor = spent,
                categorySpends = emptyList(),
                isLoading = false,
                editingTarget = editingTarget.value,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetsUiState())

    override fun onEditOverall() { editingTarget.value = EditTarget.Overall }
    override fun onEditCategory(category: ExpenseCategory) { editingTarget.value = EditTarget.Category(category) }
    override fun onDismissEdit() { editingTarget.value = null }

    override fun onSaveLimit(limitMinor: Long) {
        val target = editingTarget.value ?: return
        if (target !is EditTarget.Overall) return
        viewModelScope.launch {
            val profileId = activeProfileId.first()
            val month = selectedMonth.value.toString()
            appPreferences.setCycleBaseBudget(profileId, month, limitMinor)
            appPreferences.markBudgetMonthConfigured(profileId, month)
            editingTarget.value = null
        }
    }

    override fun onClearLimit() {
        val target = editingTarget.value ?: return
        if (target !is EditTarget.Overall) return
        viewModelScope.launch {
            val profileId = activeProfileId.first()
            appPreferences.clearCycleBaseBudget(profileId, selectedMonth.value.toString())
            editingTarget.value = null
        }
    }

    override fun onPreviousMonth() { selectedMonth.value = selectedMonth.value.minusMonths(1) }
    override fun onNextMonth() { selectedMonth.value = selectedMonth.value.plusMonths(1) }
}
