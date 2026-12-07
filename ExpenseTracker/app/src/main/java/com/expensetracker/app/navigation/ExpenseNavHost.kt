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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.expensetracker.app.core.theme.ExpenseTrackerTheme
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.prefs.ThemeMode
import com.expensetracker.app.feature.addexpense.AddExpenseScreen
import com.expensetracker.app.feature.bills.BillsScreen
import com.expensetracker.app.feature.budgets.BudgetsScreen
import com.expensetracker.app.feature.home.ModernHomeScreen
import com.expensetracker.app.feature.transactions.TransactionsScreen
import org.koin.compose.koinInject

@Composable fun ExpenseTrackerApp(notificationNavigationRequest:Long=0L,notificationNavigationAction:String?=null,notificationExpenseId:Long?=null){
 val prefs:AppPreferences=koinInject();val mode by prefs.themeMode.collectAsStateWithLifecycle(ThemeMode.SYSTEM)
 val dark=when(mode){ThemeMode.SYSTEM->isSystemInDarkTheme();ThemeMode.LIGHT->false;ThemeMode.DARK->true}
 ExpenseTrackerTheme(darkTheme=dark){
  val nav= rememberNavController();val entry by nav.currentBackStackEntryAsState();val route=entry?.destination?.route
  val showDock=route==Destination.Dashboard.route||route==Destination.Transactions.route
  Scaffold(containerColor=MaterialTheme.colorScheme.background,bottomBar={if(showDock) Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom=9.dp),contentAlignment=Alignment.Center){
   Surface(shape=RoundedCornerShape(40.dp),color=Color.Transparent,shadowElevation=18.dp,border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant.copy(alpha=.62f))){
    Box(Modifier.background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha=.94f),MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha=.88f),MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha=.94f))),RoundedCornerShape(40.dp))){
    Row(Modifier.padding(horizontal=10.dp,vertical=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(17.dp)){
     IconButton(onClick={nav.navigate(Destination.Dashboard.route){popUpTo(nav.graph.findStartDestination().id){saveState=true};launchSingleTop=true;restoreState=true}}){Icon(Icons.Default.Home,"Home",tint=if(route==Destination.Dashboard.route)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)}
     FloatingActionButton(onClick={nav.navigate(Destination.AddExpense.routeForAdd())},shape=CircleShape,containerColor=Color(0xFFFF5A16),contentColor=Color.White,modifier=Modifier.size(52.dp)){Icon(Icons.Default.Add,"Add transaction")}
     IconButton(onClick={nav.navigate(Destination.Transactions.route){popUpTo(nav.graph.findStartDestination().id){saveState=true};launchSingleTop=true;restoreState=true}}){Icon(Icons.Default.ReceiptLong,"Transactions",tint=if(route==Destination.Transactions.route)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)}
    }
    }
   }
  }}){
   NavHost(navController=nav,startDestination=Destination.Dashboard.route,modifier=Modifier.padding(it)){
    composable(Destination.Dashboard.route){ModernHomeScreen(onAddSpending={nav.navigate(Destination.AddExpense.routeForAdd())},onBillsClick={nav.navigate(Destination.Bills.route)},onMonthClick={nav.navigate(Destination.Budgets.route)})}
    composable(Destination.Transactions.route){TransactionsScreen(onEditExpenseClick={nav.navigate(Destination.AddExpense.routeForEdit(it))})}
    composable(Destination.Bills.route){BillsScreen()}
    composable(Destination.Budgets.route){BudgetsScreen()}
    composable(route=Destination.AddExpense.route,arguments=listOf(androidx.navigation.navArgument(Destination.AddExpense.ARG_EXPENSE_ID){type=androidx.navigation.NavType.LongType;defaultValue=Destination.AddExpense.NO_EXPENSE_ID},androidx.navigation.navArgument(Destination.AddExpense.ARG_INCOME){type=androidx.navigation.NavType.BoolType;defaultValue=false})){e->
     val id=e.arguments?.getLong(Destination.AddExpense.ARG_EXPENSE_ID)?.takeIf{it!=Destination.AddExpense.NO_EXPENSE_ID}
     AddExpenseScreen(expenseId=id,initialIncome=false,onNavigateBack={nav.popBackStack()})
    }
   }
  }
 }
}
