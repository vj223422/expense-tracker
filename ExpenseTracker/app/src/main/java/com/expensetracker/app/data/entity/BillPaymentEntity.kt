package com.expensetracker.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "bill_payments",
    primaryKeys = ["billId", "month"],
    foreignKeys = [ForeignKey(entity = RecurringBillEntity::class, parentColumns = ["id"], childColumns = ["billId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("month")]
)
data class BillPaymentEntity(
    val billId: Long,
    val month: String,
    val paidAtEpochMillis: Long,
    val matchedExpenseId: Long? = null
)
