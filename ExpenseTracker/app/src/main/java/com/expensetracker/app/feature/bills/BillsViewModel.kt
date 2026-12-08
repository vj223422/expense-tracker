package com.expensetracker.app.feature.bills

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.app.data.entity.BillPaymentEntity
import com.expensetracker.app.data.entity.RecurringBillEntity
import com.expensetracker.app.data.local.dao.BillDao
import com.expensetracker.app.data.repository.ProfileRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class BillRow(val bill: RecurringBillEntity, val paid: Boolean)
data class BillsState(val month: YearMonth = YearMonth.now(), val rows: List<BillRow> = emptyList()) {
    val totalMinor: Long get() = rows.sumOf { it.bill.amountMinor }
    val paidMinor: Long get() = rows.filter { it.paid }.sumOf { it.bill.amountMinor }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BillsViewModel(
    private val billDao: BillDao,
    private val profiles: ProfileRepository
) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now())
    val state = profiles.observeActiveProfileId().filterNotNull().flatMapLatest { profileId ->
        combine(month, billDao.observeBills(profileId)) { selected, bills -> selected to bills }
            .flatMapLatest { (selected, bills) ->
                billDao.observePayments(profileId, selected.toString()).let { payments ->
                    payments.combine(kotlinx.coroutines.flow.flowOf(bills)) { paid, current ->
                        BillsState(selected, current.map { BillRow(it, paid.any { p -> p.billId == it.id }) })
                    }
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BillsState())

    fun previousMonth() { month.value = month.value.minusMonths(1) }
    fun nextMonth() { month.value = month.value.plusMonths(1) }

    fun add(name: String, category: String, amountMinor: Long, dueDay: Int) {
        if (name.isBlank() || amountMinor <= 0) return
        viewModelScope.launch {
            val profileId = profilesId() ?: return@launch
            billDao.insert(RecurringBillEntity(profileId = profileId, name = name.trim(), category = category, amountMinor = amountMinor, dueDay = dueDay.coerceIn(1, 31)))
        }
    }

    fun update(billId: Long, name: String, category: String, amountMinor: Long, dueDay: Int) {
        if (name.isBlank() || amountMinor <= 0 || dueDay !in 1..31) return
        viewModelScope.launch {
            billDao.update(billId, name.trim(), category.trim().ifBlank { "Other" }, amountMinor, dueDay)
        }
    }

    fun setPaid(billId: Long, paid: Boolean) {
        viewModelScope.launch {
            val profileId = profilesId() ?: return@launch
            val currentMonth = month.value.toString()
            if (paid) billDao.markPaid(BillPaymentEntity(billId, currentMonth, System.currentTimeMillis()))
            else billDao.markUnpaid(billId, currentMonth)
        }
    }

    fun delete(billId: Long) { viewModelScope.launch { billDao.deactivate(billId) } }

    private suspend fun profilesId(): Long? = profiles.observeActiveProfileId().first()

}
