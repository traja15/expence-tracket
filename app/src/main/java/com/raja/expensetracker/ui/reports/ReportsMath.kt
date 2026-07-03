package com.raja.expensetracker.ui.reports

import com.raja.expensetracker.data.MonthlyTotal

/** Pure math, no Android imports, directly unit testable on the JVM. */
object ReportsMath {

    /** Fills in Jan..Dec with zero totals for any month absent from [totals]. */
    fun zeroFillMonths(totals: List<MonthlyTotal>): List<MonthlyTotal> {
        val byMonth = totals.associateBy { it.month }
        return (1..12).map { month -> byMonth[month] ?: MonthlyTotal(month, 0, 0) }
    }
}
