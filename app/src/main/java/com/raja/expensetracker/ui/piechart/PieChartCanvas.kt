package com.raja.expensetracker.ui.piechart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.raja.expensetracker.data.CategorySpend
import kotlin.math.min

@Composable
fun PieChartCanvas(
    data: List<CategorySpend>,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    val slices = PieChartMath.computeSlices(data)

    if (slices.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
            Text("No spending yet", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val diameter = min(size.width, size.height)
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        slices.forEachIndexed { index, slice ->
            drawArc(
                color = colors[index % colors.size],
                startAngle = slice.startAngle,
                sweepAngle = slice.sweepAngle,
                useCenter = true,
                topLeft = topLeft,
                size = Size(diameter, diameter)
            )
        }
    }
}
