package com.expensetracker.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.expensetracker.app.data.entity.RecurringBillEntity
import com.expensetracker.app.data.entity.BillPaymentEntity
import kotlinx.coroutines.flow.Flow

data class BillSpend(
    val billId: Long,
    val reservedAmountMinor: Long,
    val paidAmountMinor: Long,
    val paidAtEpochMillis: Long,
)

@Dao
interface BillDao {
    @Query("SELECT * FROM recurring_bills WHERE profileId = :profileId AND active = 1 ORDER BY dueDay, name")
    fun observeBills(profileId: Long): Flow<List<RecurringBillEntity>>

    @Query("SELECT * FROM recurring_bills WHERE id = :billId")
    suspend fun getBill(billId: Long): RecurringBillEntity?

    @Insert
    suspend fun insert(bill: RecurringBillEntity): Long

    @Query("UPDATE recurring_bills SET name = :name, category = :category, amountMinor = :amountMinor, dueDay = :dueDay WHERE id = :id")
    suspend fun update(id: Long, name: String, category: String, amountMinor: Long, dueDay: Int)

    @Query("UPDATE recurring_bills SET active = 0 WHERE id = :id")
    suspend fun deactivate(id: Long)

    @Query("SELECT * FROM bill_payments WHERE billId = :billId AND month = :month LIMIT 1")
    suspend fun getPayment(billId: Long, month: String): BillPaymentEntity?

    @Query("SELECT * FROM bill_payments WHERE month = :month AND billId IN (SELECT id FROM recurring_bills WHERE profileId = :profileId)")
    fun observePayments(profileId: Long, month: String): Flow<List<BillPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markPaid(payment: BillPaymentEntity)

    @Query("DELETE FROM bill_payments WHERE billId = :billId AND month = :month")
    suspend fun markUnpaid(billId: Long, month: String)

    @Query("SELECT b.id FROM recurring_bills b LEFT JOIN bill_payments p ON p.billId = b.id AND p.month = :month WHERE b.profileId = :profileId AND b.active = 1 AND b.amountMinor = :amountMinor AND p.billId IS NULL")
    suspend fun findUnpaidExactAmount(profileId: Long, month: String, amountMinor: Long): List<Long>

    @Query("SELECT matchedExpenseId FROM bill_payments WHERE month = :month AND matchedExpenseId IS NOT NULL AND billId IN (SELECT id FROM recurring_bills WHERE profileId = :profileId)")
    fun observeMatchedExpenseIds(profileId: Long, month: String): Flow<List<Long>>

    /**
     * One row per settled bill occurrence. If a payment is linked to an expense,
     * use the actual transaction amount; manual Paid toggles fall back to the
     * recurring bill amount so they are still reflected in total spending.
     */
    @Query("""
        SELECT
            b.id AS billId,
            b.amountMinor AS reservedAmountMinor,
            COALESCE(e.amountMinor, b.amountMinor) AS paidAmountMinor,
            p.paidAtEpochMillis AS paidAtEpochMillis
        FROM bill_payments p
        INNER JOIN recurring_bills b ON b.id = p.billId
        LEFT JOIN expenses e ON e.id = p.matchedExpenseId AND e.profileId = b.profileId
        WHERE b.profileId = :profileId AND p.month = :month
    """)
    fun observeBillSpends(profileId: Long, month: String): Flow<List<BillSpend>>
}
