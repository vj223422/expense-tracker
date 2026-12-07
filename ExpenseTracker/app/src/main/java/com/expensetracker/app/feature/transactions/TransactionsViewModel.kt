package com.expensetracker.app.feature.transactions
import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.model.Expense
import com.expensetracker.app.data.model.ExpenseCategory
import com.expensetracker.app.data.notification.toSnackbarMessage
import com.expensetracker.app.data.prefs.AppPreferences
import com.expensetracker.app.data.repository.AddExpenseResult
import com.expensetracker.app.data.repository.BudgetRepository
import com.expensetracker.app.data.repository.ExpenseRepository
import com.expensetracker.app.data.repository.ProfileRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModel(private val expenseRepository:ExpenseRepository,profiles:ProfileRepository,private val budgetRepository:BudgetRepository,private val appPreferences:AppPreferences):ViewModel(),TransactionsActions{
 private val categoryFilter=MutableStateFlow<ExpenseCategory?>(null);private val searchQuery=MutableStateFlow("");private val selectedMonth=MutableStateFlow(YearMonth.now())
 private val _effects=Channel<TransactionsEffect>(Channel.BUFFERED);val effects=_effects.receiveAsFlow()
 val uiState=profiles.observeActiveProfileId().filterNotNull().flatMapLatest{profileId->
  combine(expenseRepository.observeAllExpenses(profileId),categoryFilter,searchQuery,selectedMonth,budgetRepository.observeLimits(profileId)){expenses,filter,query,month,limits->
   val monthRows=expenses.filter{YearMonth.from(it.date)==month}
   val income=monthRows.filter{it.isIncome}.sumOf{it.amountMinor};val expense=monthRows.filterNot{it.isIncome}.sumOf{it.amountMinor}
   val budget=limits.firstOrNull{it.category==null}?.limitMinor?:appPreferences.getCycleBaseBudget(profileId,month.toString())?:0L
   val start=month.minusMonths(1).atEndOfMonth();val end=month.atEndOfMonth()
   val purseSpent=expenses.filter{!it.isIncome&&!it.date.isBefore(start)&&!it.date.isAfter(end)}.sumOf{it.amountMinor}
   val q=query.trim().lowercase()
   val rows=monthRows.filter{(filter==null||it.category==filter)&&(q.isEmpty()||listOf(it.note,it.category.displayName,it.amountMinor.toString()).any{v->v.lowercase().contains(q)})}
   TransactionsUiState(expensesByDate=rows.groupBy{it.date}.entries.sortedByDescending{it.key}.map{(date,items)->DateGroup(date,items.sortedByDescending{it.createdAtEpochMillis},items.sumOf{if(it.isIncome)it.amountMinor else -it.amountMinor})},selectedCategoryFilter=filter,searchQuery=query,selectedMonth=month,monthlyIncomeMinor=income,monthlyExpenseMinor=expense,monthlyRemainingMinor=budget-purseSpent,monthlyBudgetMinor=budget.takeIf{it>0L},isLoading=false)
  }
 }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),TransactionsUiState())
 override fun onFilterChange(category:ExpenseCategory?){categoryFilter.value=category}
 override fun onSearchQueryChange(query:String){searchQuery.value=query}
 override fun onMonthChange(month:YearMonth){selectedMonth.value=month}
 override fun onPreviousMonth(){selectedMonth.update{it.minusMonths(1)}}
 override fun onNextMonth(){selectedMonth.update{it.plusMonths(1)}}
 override suspend fun onDeleteExpense(expense:Expense):Boolean=viewModelScope.async{try{expenseRepository.deleteExpense(expense);_effects.send(TransactionsEffect.ShowUndoDelete(expense));true}catch(e:SQLiteException){_effects.send(TransactionsEffect.ShowError("Couldn't delete transaction — local storage error."));false}}.await()
 override fun onUndoDelete(expense:Expense){viewModelScope.launch{when(val result=expenseRepository.restoreExpense(expense)){is AddExpenseResult.Success->result.newAlerts.firstOrNull()?.let{_effects.send(TransactionsEffect.ShowMessage(it.toSnackbarMessage()))};is AddExpenseResult.Error->_effects.send(TransactionsEffect.ShowError(result.message))}}}
}
