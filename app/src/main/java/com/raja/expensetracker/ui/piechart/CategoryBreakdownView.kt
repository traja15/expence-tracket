package com.raja.expensetracker.ui.piechart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.raja.expensetracker.data.CategorySpend
import com.raja.expensetracker.ui.theme.ChartPalette
import java.text.NumberFormat
import java.util.Locale

private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

/**
 * Bundled pie chart + legend, for screens (like the standalone Breakdown tab)
 * that have no other competing content and can safely use their own internal
 * scroll. Screens with other content above/below (like Reports) should
 * instead compose [PieChartCanvas] and [CategoryLegendRow] directly as flat
 * items in their own single LazyColumn — nesting this LazyColumn inside
 * another scrollable container causes layout overflow.
 */
@Composable
fun CategoryBreakdownView(data: List<CategorySpend>, modifier: Modifier = Modifier) {
    val slices = PieChartMath.computeSlices(data)

    Column(modifier = modifier) {
        PieChartCanvas(
            data = data,
            colors = ChartPalette,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(200.dp)
                .align(Alignment.CenterHorizontally)
        )

        if (slices.isNotEmpty()) {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                itemsIndexed(slices, key = { _, slice -> slice.category }) { index, slice ->
                    CategoryLegendRow(slice = slice, color = ChartPalette[index % ChartPalette.size])
                }
            }
        }
    }
}

@Composable
fun CategoryLegendRow(slice: PieSlice, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color = color, shape = CircleShape)
            )
            Text(
                text = "  ${slice.category}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = "${"%.1f".format(slice.percentage)}%  ${inrFormat.format(slice.amountMinorUnits / 100.0)}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
