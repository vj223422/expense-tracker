package com.expensetracker.app.feature.budgets

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.expensetracker.app.data.model.CategorySpend
import com.expensetracker.app.data.model.ExpenseCategory
import java.time.YearMonth

sealed interface EditTarget {
    data object Overall : EditTarget
    data class Category(val category: ExpenseCategory) : EditTarget
}

sealed interface BudgetsEffect {
    data class ShowMessage(val message: String) : BudgetsEffect
}

@Immutable
data class BudgetsUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val overallLimitMinor: Long? = null,
    val overallSpentMinor: Long = 0L,
    val categorySpends: List<CategorySpend> = emptyList(),
    val isLoading: Boolean = true,
    val editingTarget: EditTarget? = null,
) {
    val overallProgress: Float
        get() = if (overallLimitMinor != null && overallLimitMinor > 0) {
            (overallSpentMinor.toDouble() / overallLimitMinor.toDouble()).toFloat()
        } else 0f
}

@Stable
interface BudgetsActions {
    fun onEditOverall()
    fun onEditCategory(category: ExpenseCategory)
    fun onDismissEdit()
    fun onSaveLimit(limitMinor: Long)
    fun onClearLimit()
    fun onPreviousMonth()
    fun onNextMonth()
}
