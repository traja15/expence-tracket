package com.raja.expensetracker.sms

import com.raja.expensetracker.data.TransactionType

data class ParsedTransaction(
    val amountMinorUnits: Long,
    val type: TransactionType,
    val merchant: String?
)
