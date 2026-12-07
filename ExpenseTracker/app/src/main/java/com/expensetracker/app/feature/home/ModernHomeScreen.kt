package com.expensetracker.app.feature.home
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.designsystem.CategoryProgressRow
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.feature.bills.BillsViewModel
import com.expensetracker.app.feature.dashboard.DashboardViewModel
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ModernHomeScreen(onAddSpending:()->Unit,onBillsClick:()->Unit,onMonthClick:()->Unit,viewModel:DashboardViewModel=koinViewModel(),billsViewModel:BillsViewModel=koinViewModel()){
 val state by viewModel.uiState.collectAsStateWithLifecycle(); val bills by billsViewModel.state.collectAsStateWithLifecycle()
 val budget=state.overallLimitMinor?:state.effectiveBudgetMinor?:0L
 // Purse includes every outgoing transaction in the previous-month-end through current-month-end window.
 val spent=state.purseSpentMinor; val purse=budget-spent
 val days=(state.yearMonth.lengthOfMonth()-state.selectedDate.dayOfMonth+1).coerceAtLeast(1)
 val daily=(purse.coerceAtLeast(0L)/days); val todayLeft=(daily-state.selectedDaySpentMinor).coerceAtLeast(0L)
 val progress=if(budget>0L)(spent.toFloat()/budget.toFloat()).coerceIn(0f,1f) else 0f
 val text=MaterialTheme.colorScheme.onBackground; val muted=MaterialTheme.colorScheme.onSurfaceVariant; val accent=MaterialTheme.colorScheme.primary
 LazyColumn(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),contentPadding=PaddingValues(start=18.dp,top=18.dp,end=18.dp,bottom=116.dp),verticalArrangement=Arrangement.spacedBy(22.dp)){
  item { Row(verticalAlignment=Alignment.CenterVertically){ Surface(Modifier.size(42.dp),shape=CircleShape,color=accent.copy(alpha=.16f)){Box(contentAlignment=Alignment.Center){Text("₹",color=accent,fontWeight=FontWeight.Bold,fontSize=22.sp)}}; Column(Modifier.weight(1f).padding(start=12.dp)){Text("Good morning",color=muted,style=MaterialTheme.typography.bodySmall);Text("Your finances",color=text,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold,maxLines=1)}; Icon(Icons.Default.AccountBalanceWallet,null,tint=accent,modifier=Modifier.size(24.dp))} }
  item { Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(Color(0xFF741421),Color(0xFFE33C24),Color(0xFFFF7138)))).padding(horizontal=22.dp,vertical=23.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
    Text("SPENT THIS MONTH",color=Color.White.copy(alpha=.8f),style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.SemiBold)
    Text(spent.formatAsCurrency(),color=Color.White,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.ExtraBold,maxLines=1,softWrap=false)
    Text("of "+budget.formatAsCurrency()+" budget",color=Color.White,style=MaterialTheme.typography.bodyMedium)
    LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth().height(9.dp).clip(CircleShape),color=Color.White,trackColor=Color.White.copy(alpha=.22f))
    Text((progress*100).toInt().toString()+"% used  ·  "+days+" days left",color=Color.White,style=MaterialTheme.typography.bodySmall)
  }}
  item { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){ Metric("Budget",budget.formatAsCurrency(),Icons.Default.AccountBalanceWallet,accent,Modifier.weight(1f));Metric("Bills",bills.totalMinor.formatAsCurrency(),Icons.Default.CalendarMonth,Color(0xFFB56BE8),Modifier.weight(1f));Metric("Spent",spent.formatAsCurrency(),Icons.Default.TrendingUp,Color(0xFFE65C59),Modifier.weight(1f));Metric("Left",purse.formatAsCurrency(),Icons.Default.ReceiptLong,Color(0xFF20B77A),Modifier.weight(1f))} }
  item { Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){Text("Daily spending",Modifier.weight(1f),color=text,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);Text(state.selectedDate.format(DateTimeFormatter.ofPattern("d MMM",Locale.getDefault())),color=muted,style=MaterialTheme.typography.labelMedium)}
   Row(verticalAlignment=Alignment.Bottom){Text(daily.formatAsCurrency(),color=accent,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold,maxLines=1);Text(" / day",color=muted,modifier=Modifier.padding(start=5.dp,bottom=4.dp));Spacer(Modifier.weight(1f));Column(horizontalAlignment=Alignment.End){Text("Spent "+state.selectedDaySpentMinor.formatAsCurrency(),color=muted,style=MaterialTheme.typography.labelSmall);Text(todayLeft.formatAsCurrency()+" left",color=Color(0xFF20B77A),fontWeight=FontWeight.Bold)}}
   LinearProgressIndicator(progress={if(daily>0L)(state.selectedDaySpentMinor.toFloat()/daily.toFloat()).coerceIn(0f,1f) else 0f},modifier=Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),color=accent,trackColor=MaterialTheme.colorScheme.surfaceVariant)
  }}
  item { Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){Text("Recurring bills",Modifier.weight(1f),color=text,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);TextButton(onClick=onBillsClick){Text("View all")}}
   if(bills.rows.isEmpty()) Text("No recurring bills added yet",color=muted)
   else bills.rows.sortedBy{it.bill.dueDay}.take(3).forEachIndexed{index,row->
    Row(Modifier.fillMaxWidth().padding(vertical=7.dp),verticalAlignment=Alignment.CenterVertically){
     Surface(Modifier.size(38.dp),shape=CircleShape,color=accent.copy(alpha=.12f)){Box(contentAlignment=Alignment.Center){Icon(Icons.Default.Home,null,tint=accent,modifier=Modifier.size(19.dp))}}
     Column(Modifier.weight(1f).padding(horizontal=12.dp)){Text(row.bill.name,color=text,style=MaterialTheme.typography.bodyLarge,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text("Due "+row.bill.dueDay.toString()+suffix(row.bill.dueDay),color=muted,style=MaterialTheme.typography.bodySmall)}
     Text(row.bill.amountMinor.formatAsCurrency(),color=text,style=MaterialTheme.typography.bodyMedium,fontWeight=FontWeight.Bold,maxLines=1,softWrap=false)
    }
    if(index<minOf(2,bills.rows.size-1)) HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.5f))
   }
  }}
  item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){Text("Top spending",Modifier.weight(1f),color=text,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);TextButton(onClick=onMonthClick){Text("This month")}}
   if(state.categorySpends.isEmpty()) Text("Your category spending will appear here",color=muted)
   else state.categorySpends.take(5).forEach{CategoryProgressRow(it,Modifier.fillMaxWidth())}
  }}
 }
}
@Composable private fun Metric(label:String,value:String,icon:androidx.compose.ui.graphics.vector.ImageVector,tint:Color,modifier:Modifier){
 Column(modifier,horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){Icon(icon,null,tint=tint,modifier=Modifier.size(19.dp));Text(label,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.labelSmall,maxLines=1);Text(value,color=MaterialTheme.colorScheme.onBackground,style=MaterialTheme.typography.labelMedium,fontWeight=FontWeight.Bold,maxLines=1,softWrap=false,overflow=TextOverflow.Ellipsis,fontSize=10.sp)}
}
private fun suffix(day:Int)=when{day in 11..13->"th";day%10==1->"st";day%10==2->"nd";day%10==3->"rd";else->"th"}
