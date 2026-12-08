package com.expensetracker.app.feature.dashboard

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.expensetracker.app.data.model.CategorySpend
import com.expensetracker.app.data.model.Expense
import java.time.LocalDate
import java.time.YearMonth

@Immutable
data class DashboardUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val totalSpentMinor: Long = 0L,
    val totalIncomeMinor: Long = 0L,
    val overallLimitMinor: Long? = null,
    val carryForwardMinor: Long = 0L,
    val categorySpends: List<CategorySpend> = emptyList(),
    val recentExpenses: List<Expense> = emptyList(),
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDaySpentMinor: Long = 0L,
    val spentThroughSelectedDateMinor: Long = 0L,
    val purseSpentMinor: Long = 0L,
    /** Actual remaining variable-spending balance after bill reservations and settlements. */
    val purseMinor: Long = 0L,
    val reservedBillsMinor: Long = 0L,
    val billPaidMinor: Long = 0L,
    val variableSpentMinor: Long = 0L,
    val selectedDayExpenses: List<Expense> = emptyList(),
    val allTimeSpentMinor: Long = 0L,
    val allTimeIncomeMinor: Long = 0L,
    val daysWithTransactions: Set<LocalDate> = emptySet(),
    val isLoading: Boolean = true,
) {
    val effectiveBudgetMinor: Long?
        get() = overallLimitMinor?.plus(totalIncomeMinor)?.plus(carryForwardMinor)

    val overallProgress: Float
        get() = effectiveBudgetMinor?.takeIf { it > 0L }?.let {
            (totalSpentMinor.toDouble() / it.toDouble()).toFloat()
        } ?: 0f

    /** Remaining uncommitted spending money after reservations and bill settlements. */
    val remainingMinor: Long
        get() = purseMinor
}

sealed interface DashboardEffect {
    data class ShowUndoDelete(val expense: Expense) : DashboardEffect
    data class ShowMessage(val message: String) : DashboardEffect
    data class ShowError(val message: String) : DashboardEffect
}

@Stable
interface DashboardActions {
    suspend fun onDeleteExpense(expense: Expense): Boolean
    fun onUndoDelete(expense: Expense)
    fun onPreviousMonth()
    fun onNextMonth()
}
