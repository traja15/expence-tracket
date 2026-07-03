package com.raja.expensetracker.ui.piechart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.ui.theme.ChartPalette
import java.text.NumberFormat
import java.util.Locale

private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

@Composable
fun PieChartScreen(repository: ExpenseRepository) {
    val viewModel: PieChartViewModel = viewModel(factory = PieChartViewModel.factory(repository))
    val categorySpend by viewModel.categorySpend.collectAsState()
    val slices = PieChartMath.computeSlices(categorySpend)

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        PieChartCanvas(
            data = categorySpend,
            colors = ChartPalette,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        if (slices.isNotEmpty()) {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                itemsIndexed(slices, key = { _, slice -> slice.category }) { index, slice ->
                    val color = ChartPalette[index % ChartPalette.size]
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
            }
        }
    }
}
