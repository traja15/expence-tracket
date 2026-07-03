package com.raja.expensetracker.data

data class MonthlyTotal(
    val month: Int,
    val debitMinorUnits: Long,
    val creditMinorUnits: Long
)
