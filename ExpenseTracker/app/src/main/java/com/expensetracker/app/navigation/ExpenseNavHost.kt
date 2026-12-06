package com.expensetracker.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.expensetracker.app.core.theme.ExpenseTrackerTheme
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.feature.addexpense.AddExpenseScreen
import com.expensetracker.app.feature.budgets.BudgetsScreen
import com.expensetracker.app.feature.bills.BillsScreen
import com.expensetracker.app.feature.home.ModernHomeScreen
import com.expensetracker.app.feature.transactions.TransactionsScreen
import org.koin.compose.koinInject

@Composable
fun ExpenseTrackerApp(
    notificationNavigationRequest: Long = 0L,
    notificationNavigationAction: String? = null,
    notificationExpenseId: Long? = null,
) {
    val appPreferences: AppPreferences = koinInject()
    val themeMode by appPreferences.themeMode.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    ExpenseTrackerTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val isAddBill = currentRoute == Destination.AddExpense.route

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color(0xFFF6F8FC),
            bottomBar = {
                if (!isAddBill) {
                    NavigationBar(
                        containerColor = androidx.compose.ui.graphics.Color.White,
                        tonalElevation = 0.dp,
                    ) {
                        NavigationBarItem(
                            selected = currentRoute == Destination.Dashboard.route,
                            onClick = {
                                navController.navigate(Destination.Dashboard.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                            label = { Text("Home") },
                        )
                        NavigationBarItem(
                            selected = currentRoute == Destination.Transactions.route,
                            onClick = {
                                navController.navigate(Destination.Transactions.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Transactions") },
                            label = { Text("Transactions") },
                        )
                        NavigationBarItem(
                            selected = currentRoute == Destination.Budgets.route,
                            onClick = {
                                navController.navigate(Destination.Budgets.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Month") },
                            label = { Text("Month") },
                        )
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Destination.Dashboard.route,
                modifier = androidx.compose.ui.Modifier.padding(innerPadding),
            ) {
                composable(Destination.Dashboard.route) {
                    ModernHomeScreen(
                        onAddSpending = { navController.navigate(Destination.AddExpense.routeForAdd()) },
                        onBillsClick = { navController.navigate(Destination.Bills.route) },
                        onMonthClick = { navController.navigate(Destination.Budgets.route) },
                    )
                }
                composable(Destination.Transactions.route) {
                    TransactionsScreen(onEditExpenseClick = { expenseId ->
                        navController.navigate(Destination.AddExpense.routeForEdit(expenseId))
                    })
                }
                composable(Destination.Bills.route) { BillsScreen() }
                composable(Destination.Budgets.route) { BudgetsScreen() }
                composable(
                    route = Destination.AddExpense.route,
                    arguments = listOf(
                        androidx.navigation.navArgument(Destination.AddExpense.ARG_EXPENSE_ID) {
                            type = androidx.navigation.NavType.LongType
                            defaultValue = Destination.AddExpense.NO_EXPENSE_ID
                        },
                        androidx.navigation.navArgument(Destination.AddExpense.ARG_INCOME) {
                            type = androidx.navigation.NavType.BoolType
                            defaultValue = false
                        },
                    ),
                ) { entry ->
                    val expenseId = entry.arguments?.getLong(Destination.AddExpense.ARG_EXPENSE_ID)
                        ?.takeIf { it != Destination.AddExpense.NO_EXPENSE_ID }
                    AddExpenseScreen(
                        expenseId = expenseId,
                        initialIncome = false,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
