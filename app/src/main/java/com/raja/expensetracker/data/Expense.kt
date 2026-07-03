package com.raja.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountMinorUnits: Long,
    val type: TransactionType,
    val category: String?,
    val timestamp: Long,
    val rawSmsBody: String,
    val senderAddress: String,
    val merchant: String? = null
)
