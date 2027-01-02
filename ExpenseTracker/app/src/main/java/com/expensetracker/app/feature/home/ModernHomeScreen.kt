package com.expensetracker.app.feature.home

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.designsystem.ThemeModeSwitch
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.budgets.BudgetsViewModel
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun ModernHomeScreen(
    onAddSpending: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onBillsClick: () -> Unit,
    onMonthClick: () -> Unit,
    onOpenTransactions: () -> Unit,
    onMenuClick: () -> Unit,
    openBudgetDialog: Boolean,
    onBudgetDialogOpened: () -> Unit,
    isDark: Boolean,
    onThemeSelected: (ThemeMode) -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
    billsViewModel: BillsViewModel = koinViewModel(),
    budgetsViewModel: BudgetsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bills by billsViewModel.state.collectAsStateWithLifecycle()
    var showBudgetManager by remember { mutableStateOf(false) }
    var showBillsManager by remember { mutableStateOf(false) }

    LaunchedEffect(openBudgetDialog) {
        if (openBudgetDialog) {
            showBudgetManager = true
            onBudgetDialogOpened()
        }
    }

    LaunchedEffect(state.yearMonth) {
        billsViewModel.changeMonth(state.yearMonth)
    }

    CalendarFirstHomeContent(
        state = state,
        bills = bills,
        isDark = isDark,
        onSelectDate = viewModel::onSelectDate,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onAddExpense = onAddSpending,
        onEditExpense = onEditExpense,
        onDeleteExpense = viewModel::onDeleteExpense,
        onOpenBills = onBillsClick,
        onOpenBudget = { showBudgetManager = true },
        onOpenTransactions = onOpenTransactions,
        onMenuClick = onMenuClick,
        onThemeSelected = onThemeSelected,
    )

    HomeManagementDialogs(
        showBudget = showBudgetManager,
        onDismissBudget = { showBudgetManager = false },
        budgetViewModel = budgetsViewModel,
        showBills = showBillsManager,
        onDismissBills = { showBillsManager = false },
        billsViewModel = billsViewModel,
        isDark = isDark,
    )
}
