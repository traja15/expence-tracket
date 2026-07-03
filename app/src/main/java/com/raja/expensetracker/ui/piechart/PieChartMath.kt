package com.raja.expensetracker.ui.piechart

import com.raja.expensetracker.data.CategorySpend

data class PieSlice(
    val category: String,
    val amountMinorUnits: Long,
    val startAngle: Float,
    val sweepAngle: Float,
    val percentage: Float
)

/** Pure math, no Android imports, so it's directly unit testable on the JVM. */
object PieChartMath {

    fun computeSlices(data: List<CategorySpend>): List<PieSlice> {
        val total = data.sumOf { it.totalAmountMinorUnits }
        if (total <= 0) return emptyList()

        var startAngle = -90f
        val slices = mutableListOf<PieSlice>()
        data.forEachIndexed { index, item ->
            val fraction = item.totalAmountMinorUnits.toFloat() / total.toFloat()
            val sweep = if (index == data.lastIndex) {
                360f - startAngle - 90f
            } else {
                fraction * 360f
            }
            slices += PieSlice(
                category = item.category,
                amountMinorUnits = item.totalAmountMinorUnits,
                startAngle = startAngle,
                sweepAngle = sweep,
                percentage = fraction * 100f
            )
            startAngle += sweep
        }
        return slices
    }
}
