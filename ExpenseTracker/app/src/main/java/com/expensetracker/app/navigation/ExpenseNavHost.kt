package com.expensetracker.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
            topBar = {
                if (!isAddBill) {
                    TopAppBar(
                        title = {
                            Text(
                                if (currentRoute == Destination.Budgets.route) "Monthly Budget" else "Bills",
                                style = MaterialTheme.typography.titleLarge,
                            )
                        },
                    )
                }
            },
            bottomBar = {
                if (!isAddBill) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentRoute == Destination.Budgets.route,
                            onClick = {
                                navController.navigate(Destination.Budgets.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Budget") },
                            label = { Text("Budget") },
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
                            icon = { Icon(Icons.Filled.ReceiptLong, contentDescription = "Bills") },
                            label = { Text("Bills") },
                        )
                    }
                }
            },
            floatingActionButton = {
                if (!isAddBill) {
                    FloatingActionButton(
                        onClick = { navController.navigate(Destination.AddExpense.routeForAdd()) },
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add bill")
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Destination.Budgets.route,
                modifier = Modifier,
            ) {
                composable(Destination.Budgets.route) { BudgetsScreen() }
                composable(Destination.Transactions.route) {
                    TransactionsScreen(
                        onEditExpenseClick = { navController.navigate(Destination.AddExpense.routeForEdit(it)) },
                    )
                }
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
