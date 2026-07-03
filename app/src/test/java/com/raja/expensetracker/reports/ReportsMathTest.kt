package com.raja.expensetracker.reports

import com.raja.expensetracker.data.MonthlyTotal
import com.raja.expensetracker.ui.reports.ReportsMath
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportsMathTest {

    @Test
    fun `zero fills all 12 months when data is empty`() {
        val result = ReportsMath.zeroFillMonths(emptyList())

        assertEquals(12, result.size)
        result.forEachIndexed { index, total ->
            assertEquals(index + 1, total.month)
            assertEquals(0L, total.debitMinorUnits)
            assertEquals(0L, total.creditMinorUnits)
        }
    }

    @Test
    fun `preserves existing month totals and fills the rest with zero`() {
        val input = listOf(
            MonthlyTotal(month = 3, debitMinorUnits = 5000, creditMinorUnits = 1000),
            MonthlyTotal(month = 7, debitMinorUnits = 2000, creditMinorUnits = 0)
        )

        val result = ReportsMath.zeroFillMonths(input)

        assertEquals(12, result.size)
        assertEquals(MonthlyTotal(3, 5000, 1000), result[2])
        assertEquals(MonthlyTotal(7, 2000, 0), result[6])
        assertEquals(MonthlyTotal(1, 0, 0), result[0])
        assertEquals(MonthlyTotal(12, 0, 0), result[11])
    }

    @Test
    fun `result is always ordered January through December`() {
        val input = listOf(MonthlyTotal(month = 12, debitMinorUnits = 1, creditMinorUnits = 0))

        val result = ReportsMath.zeroFillMonths(input)

        assertEquals((1..12).toList(), result.map { it.month })
    }
}
