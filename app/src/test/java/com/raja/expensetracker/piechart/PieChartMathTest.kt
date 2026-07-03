package com.raja.expensetracker.piechart

import com.raja.expensetracker.data.CategorySpend
import com.raja.expensetracker.ui.piechart.PieChartMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PieChartMathTest {

    @Test
    fun `empty data produces no slices`() {
        assertTrue(PieChartMath.computeSlices(emptyList()).isEmpty())
    }

    @Test
    fun `single category fills full circle`() {
        val slices = PieChartMath.computeSlices(listOf(CategorySpend("Food", 10000)))

        assertEquals(1, slices.size)
        assertEquals(-90f, slices[0].startAngle)
        assertEquals(360f, slices[0].sweepAngle, 0.001f)
        assertEquals(100f, slices[0].percentage, 0.001f)
    }

    @Test
    fun `multiple categories sum sweep angles to 360 degrees`() {
        val data = listOf(
            CategorySpend("Food", 5000),
            CategorySpend("Transport", 3000),
            CategorySpend("Shopping", 2000)
        )

        val slices = PieChartMath.computeSlices(data)

        assertEquals(3, slices.size)
        val totalSweep = slices.sumOf { it.sweepAngle.toDouble() }
        assertEquals(360.0, totalSweep, 0.01)

        assertEquals(50f, slices[0].percentage, 0.01f)
        assertEquals(30f, slices[1].percentage, 0.01f)
        assertEquals(20f, slices[2].percentage, 0.01f)
    }

    @Test
    fun `sweep angles are contiguous starting from top`() {
        val data = listOf(
            CategorySpend("A", 1),
            CategorySpend("B", 1),
            CategorySpend("C", 1)
        )

        val slices = PieChartMath.computeSlices(data)

        assertEquals(-90f, slices[0].startAngle)
        assertEquals(slices[0].startAngle + slices[0].sweepAngle, slices[1].startAngle, 0.001f)
        assertEquals(slices[1].startAngle + slices[1].sweepAngle, slices[2].startAngle, 0.001f)
    }
}
