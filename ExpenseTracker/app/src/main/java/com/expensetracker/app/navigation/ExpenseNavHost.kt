package com.expensetracker.app.navigation
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.foundation.layout.BoxWithConstraints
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
        var drawerOpen by remember { mutableStateOf(false) }
        var openBudgetFromDrawer by remember { mutableStateOf(false) }
        val drawerProgress by androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (drawerOpen) 1f else 0f,
            animationSpec = androidx.compose.animation.core.tween(420),
            label = "global-drawer",
        )
        val density = androidx.compose.ui.platform.LocalDensity.current
        BoxWithConstraints(Modifier.fillMaxSize().background(if (dark) Color(0xFF17191D) else Color(0xFFF8F9FC))) {
            val drawerWidth = maxWidth * 0.82f
            val drawerWidthPx = with(density) { drawerWidth.toPx() }
            Box(Modifier.fillMaxSize().graphicsLayer {
                translationX = drawerWidthPx * drawerProgress
                scaleX = 1f - 0.10f * drawerProgress
                scaleY = 1f - 0.055f * drawerProgress
                rotationY = -10f * drawerProgress
                cameraDistance = 18f * density.density
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                shape = RoundedCornerShape(30.dp)
                clip = true
                shadowElevation = 18.dp.toPx() * drawerProgress
            }) {
                NavHost(navController = nav, startDestination = Destination.Dashboard.route, modifier = Modifier.fillMaxSize()) {
                    composable(Destination.Dashboard.route) {
                        ModernHomeScreen(
                            onAddSpending = { nav.navigate(Destination.AddExpense.routeForAdd()) },
                            onEditExpense = { nav.navigate(Destination.AddExpense.routeForEdit(it)) },
                            onBillsClick = { nav.navigate(Destination.Bills.route) },
                            onMonthClick = { nav.navigate(Destination.Transactions.route) },
                            onOpenTransactions = { nav.navigate(Destination.Transactions.route) },
                            onMenuClick = { drawerOpen = true },
                            openBudgetDialog = openBudgetFromDrawer,
                            onBudgetDialogOpened = { openBudgetFromDrawer = false },
                            isDark = dark,
                            onThemeSelected = { selectedMode -> scope.launch { prefs.setThemeMode(selectedMode) } },
                        )
                    }
                    composable(Destination.Transactions.route) {
                        TransactionsScreen(
                            onEditExpenseClick = { nav.navigate(Destination.AddExpense.routeForEdit(it)) },
                            onMenuClick = { drawerOpen = true },
                        )
                    }
                    composable(Destination.Bills.route) { BillsScreen(onMenuClick = { drawerOpen = true }) }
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
            if (drawerProgress > 0.001f) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .22f * drawerProgress)).clickable { drawerOpen = false })
                Surface(
                    Modifier.fillMaxHeight().width(drawerWidth)
                        .graphicsLayer { translationX = -drawerWidthPx * (1f - drawerProgress) },
                    color = if (dark) Color(0xFF1B2027) else Color(0xFFF7F8FA),
                    shape = RoundedCornerShape(topEnd = 34.dp, bottomEnd = 34.dp),
                    shadowElevation = 16.dp,
                ) {
                    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp, vertical = 18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(shape = RoundedCornerShape(16.dp), color = if (dark) Color(0xFF2A313A) else Color(0xFFE9EDF0)) {
                                Icon(Icons.Default.ShoppingCart, null, tint = darkAccent, modifier = Modifier.padding(13.dp).size(28.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Expense", color = MaterialTheme.colorScheme.onBackground, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text("Expense & Bills Tracker", color = darkTextSecondary, fontSize = 12.sp)
                            }
                            IconButton(onClick = { drawerOpen = false }) { Icon(Icons.Default.Close, "Close menu") }
                        }
                        Spacer(Modifier.height(24.dp))
                        HorizontalDivider(color = if (dark) Color(0xFF343B44) else Color(0xFFE1E5E9))
                        Spacer(Modifier.height(22.dp))
                        GlobalDrawerItem("Home", Icons.Default.Home, route == Destination.Dashboard.route && !openBudgetFromDrawer, dark) {
                            drawerOpen = false
                            openBudgetFromDrawer = false
                            nav.navigate(Destination.Dashboard.route) { launchSingleTop = true }
                        }
                        GlobalDrawerItem("Budget", Icons.Default.CalendarMonth, route == Destination.Dashboard.route && openBudgetFromDrawer, dark) {
                            drawerOpen = false
                            if (route != Destination.Dashboard.route) {
                                nav.navigate(Destination.Dashboard.route) {
                                    popUpTo(Destination.Dashboard.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                            openBudgetFromDrawer = true
                        }
                        GlobalDrawerItem("Expenses", Icons.Default.ShoppingCart, route == Destination.Transactions.route, dark) {
                            drawerOpen = false
                            nav.navigate(Destination.Transactions.route) { launchSingleTop = true }
                        }
                        GlobalDrawerItem("Bills", Icons.Default.ReceiptLong, route == Destination.Bills.route, dark) {
                            drawerOpen = false
                            nav.navigate(Destination.Bills.route) { launchSingleTop = true }
                        }
                        Spacer(Modifier.weight(1f))
                        HorizontalDivider(color = if (dark) Color(0xFF343B44) else Color(0xFFE1E5E9))
                        Button(
                            onClick = { drawerOpen = false; nav.navigate(Destination.AddExpense.routeForAdd()) },
                            modifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = darkAccent, contentColor = darkOnAccent),
                        ) {
                            Icon(Icons.Default.Add, null); Spacer(Modifier.width(10.dp)); Text("Add Expense", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

    }
}


@Composable
private fun GlobalDrawerItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
) {
    val foreground = if (dark) Color(0xFFF3F4F7) else Color(0xFF252A31)
    val muted = if (dark) Color(0xFFB7BBC5) else Color(0xFF687087)
    Row(
        Modifier.fillMaxWidth().padding(bottom = 6.dp).background(
            if (selected) Color(0xFF2B3A35) else Color.Transparent,
            RoundedCornerShape(16.dp),
        ).then(Modifier).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (selected) darkAccent else muted, modifier = Modifier.size(23.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = foreground, fontSize = 16.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}
