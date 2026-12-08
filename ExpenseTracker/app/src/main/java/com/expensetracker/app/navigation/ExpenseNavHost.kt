package com.expensetracker.app.navigation
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.expensetracker.app.core.theme.ExpenseTrackerTheme
import com.expensetracker.app.core.theme.darkAccent
import com.expensetracker.app.core.theme.darkOnAccent
import com.expensetracker.app.core.theme.darkOutline
import com.expensetracker.app.core.theme.darkSurface
import com.expensetracker.app.core.theme.darkTextSecondary
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.feature.addexpense.AddExpenseScreen
import com.expensetracker.app.feature.bills.BillsScreen
import com.expensetracker.app.feature.budgets.BudgetsScreen
import com.expensetracker.app.feature.home.ModernHomeScreen
import com.expensetracker.app.feature.transactions.TransactionsScreen
import org.koin.compose.koinInject

@Composable
fun ExpenseTrackerApp(notificationNavigationRequest: Long = 0L, notificationNavigationAction: String? = null, notificationExpenseId: Long? = null) {
    val prefs: AppPreferences = koinInject()
    val mode by prefs.themeMode.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
    val scope = rememberCoroutineScope()
    val dark = when (mode) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.LIGHT -> false; ThemeMode.DARK -> true }
    ExpenseTrackerTheme(darkTheme = dark) {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val route = entry?.destination?.route
        val showDock = route == Destination.Dashboard.route || route == Destination.Transactions.route
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showDock) {
                    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 14.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(0.5f).widthIn(max = 300.dp).height(58.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Transparent,
                            shadowElevation = 18.dp,
                            border = BorderStroke(1.dp, if (dark) darkOutline else Color(0xFF0F172A).copy(alpha = .08f)),
                        ) {
                            Box(
                                Modifier.background(
                                    Brush.horizontalGradient(
                                        if (dark) listOf(darkSurface, darkSurface, darkSurface)
                                        else listOf(Color(0xE6FFFFFF), Color(0xD9FFFFFF), Color(0xE6FFFFFF))
                                    ), RoundedCornerShape(999.dp)
                                ).padding(horizontal = 8.dp),
                            ) {
                                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    IconButton(onClick = {
                                        nav.navigate(Destination.Dashboard.route) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true; restoreState = true
                                        }
                                    }, modifier = Modifier.size(40.dp)) {
                                        Icon(Icons.Default.Home, "Home", tint = if (route == Destination.Dashboard.route) if (dark) darkAccent else MaterialTheme.colorScheme.onBackground else if (dark) darkTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                                    }
                                    FloatingActionButton(
                                        onClick = { nav.navigate(Destination.AddExpense.routeForAdd()) },
                                        shape = CircleShape,
                                        containerColor = if (dark) darkAccent else Color(0xFFFF6508),
                                        contentColor = if (dark) darkOnAccent else Color.White,
                                        modifier = Modifier.size(48.dp),
                                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp, pressedElevation = 10.dp),
                                    ) { Icon(Icons.Default.Add, "Add transaction", modifier = Modifier.size(21.dp)) }
                                    IconButton(onClick = {
                                        nav.navigate(Destination.Transactions.route) {
                                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true; restoreState = true
                                        }
                                    }, modifier = Modifier.size(48.dp)) {
                                        Icon(Icons.Default.ReceiptLong, "Transactions", tint = if (route == Destination.Transactions.route) if (dark) darkAccent else MaterialTheme.colorScheme.onBackground else if (dark) darkTextSecondary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(navController = nav, startDestination = Destination.Dashboard.route, modifier = Modifier.padding(padding)) {
                composable(Destination.Dashboard.route) {
                    ModernHomeScreen(
                        onAddSpending = { nav.navigate(Destination.AddExpense.routeForAdd()) },
                        onBillsClick = { nav.navigate(Destination.Bills.route) },
                        onMonthClick = { nav.navigate(Destination.Budgets.route) },
                        isDark = dark,
                        onThemeSelected = { selectedMode ->
                            scope.launch { prefs.setThemeMode(selectedMode) }
                        },
                    )
                }
                composable(Destination.Transactions.route) {
                    TransactionsScreen(onEditExpenseClick = { nav.navigate(Destination.AddExpense.routeForEdit(it)) })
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
                ) { e ->
                    val id = e.arguments?.getLong(Destination.AddExpense.ARG_EXPENSE_ID)?.takeIf { it != Destination.AddExpense.NO_EXPENSE_ID }
                    AddExpenseScreen(expenseId = id, initialIncome = false, onNavigateBack = { nav.popBackStack() })
                }
            }
        }
    }
}
