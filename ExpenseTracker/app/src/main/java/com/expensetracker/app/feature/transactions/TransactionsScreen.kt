package com.expensetracker.app.feature.transactions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.expensetracker.app.core.theme.backgroundDark\nimport com.expensetracker.app.core.theme.darkError\nimport com.expensetracker.app.core.theme.darkSuccess\nimport com.expensetracker.app.core.designsystem.color
import com.expensetracker.app.core.designsystem.icon
import com.expensetracker.app.core.util.formatAsCurrency
import com.expensetracker.app.data.model.Expense
import org.koin.androidx.compose.koinViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable fun TransactionsScreen(onEditExpenseClick:(Long)->Unit,viewModel:com.expensetracker.app.feature.transactions.TransactionsViewModel=koinViewModel()){
 val state by viewModel.uiState.collectAsStateWithLifecycle();var type by remember{mutableStateOf("All")}
 val text=MaterialTheme.colorScheme.onBackground;val muted=MaterialTheme.colorScheme.onSurfaceVariant;val isDark=MaterialTheme.colorScheme.background==backgroundDark
 val groups=state.expensesByDate.mapNotNull{g->val rows=g.expenses.filter{when(type){"Expense"->!it.isIncome;"Income"->it.isIncome;else->true}};if(rows.isEmpty())null else g.copy(expenses=rows)}
 Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)){
  Column(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   Text("Transactions",color=text,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
   Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=viewModel::onPreviousMonth){Icon(Icons.Default.ChevronLeft,"Previous month")};Text(state.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy",Locale.getDefault())),Modifier.weight(1f),color=text,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);IconButton(onClick=viewModel::onNextMonth){Icon(Icons.Default.ChevronRight,"Next month")}}
   OutlinedTextField(value=state.searchQuery,onValueChange=viewModel::onSearchQueryChange,modifier=Modifier.fillMaxWidth(),singleLine=true,leadingIcon={Icon(Icons.Default.Search,null)},placeholder={Text("Search transactions")})
   Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf("All","Expense","Income").forEach{label->FilterChip(selected=type==label,onClick={type=label},label={Text(label,maxLines=1)})}}
  }
  Column(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Spent this month",color=muted,style=MaterialTheme.typography.labelMedium);Text(state.monthlyExpenseMinor.formatAsCurrency(),color=text,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold,maxLines=1,softWrap=false)};Column(horizontalAlignment=Alignment.End){Text("Income",color=muted,style=MaterialTheme.typography.labelMedium);Text(state.monthlyIncomeMinor.formatAsCurrency(),color=if(isDark)darkSuccess else Color(0xFF20B77A),style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,maxLines=1,softWrap=false)}}
   Text("Purse left  "+state.monthlyRemainingMinor.formatAsCurrency(),color=if(state.monthlyRemainingMinor>=0L)Color(0xFF20B77A) else if(isDark)darkError else Color(0xFFE65C59),style=MaterialTheme.typography.labelLarge,fontWeight=FontWeight.Bold)
  }
  if(groups.isEmpty()){Column(Modifier.fillMaxSize().padding(30.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Icon(Icons.Default.CalendarMonth,null,tint=muted,modifier=Modifier.size(42.dp));Text("No transactions found",color=text,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=12.dp));Text("Your income and expenses will appear here.",color=muted)}}
  else LazyColumn(Modifier.fillMaxWidth().weight(1f),contentPadding=PaddingValues(start=20.dp,top=6.dp,end=20.dp,bottom=112.dp),verticalArrangement=Arrangement.spacedBy(2.dp)){
   groups.forEach{group->item(key="date-"+group.date){Text(group.date.format(DateTimeFormatter.ofPattern("EEE, d MMM",Locale.getDefault())),Modifier.fillMaxWidth().padding(top=15.dp,bottom=6.dp),color=text,style=MaterialTheme.typography.titleSmall,fontWeight=FontWeight.Bold)};items(group.expenses,key={it.id}){expense->TransactionRow(expense){onEditExpenseClick(expense.id)};HorizontalDivider(color=MaterialTheme.colorScheme.outlineVariant.copy(alpha=.45f))}}
  }
 }
}
@Composable private fun TransactionRow(expense:Expense,onClick:()->Unit){
 val isDark=MaterialTheme.colorScheme.background==backgroundDark\n val tint=if(expense.isIncome)if(isDark)darkSuccess else Color(0xFF20B77A) else expense.category.color()
 Row(Modifier.fillMaxWidth().clickable(onClick=onClick).padding(vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
  Surface(Modifier.size(42.dp),shape=CircleShape,color=tint.copy(alpha=.14f)){Icon(expense.category.icon(),null,tint=tint,modifier=Modifier.padding(10.dp))}
  Column(Modifier.weight(1f).padding(horizontal=12.dp)){Text(expense.note.substringBefore(" [SMS]").ifBlank{expense.category.displayName},color=MaterialTheme.colorScheme.onBackground,style=MaterialTheme.typography.bodyLarge,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text(expense.category.displayName,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodySmall,maxLines=1)}
  Text((if(expense.isIncome)"+" else "−")+expense.amountMinor.formatAsCurrency(),color=tint,style=MaterialTheme.typography.bodyLarge,fontWeight=FontWeight.Bold,maxLines=1,softWrap=false)
 }
}
