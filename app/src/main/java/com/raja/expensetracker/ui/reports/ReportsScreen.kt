package com.raja.expensetracker.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.data.MonthlyTotal
import com.raja.expensetracker.ui.piechart.CategoryLegendRow
import com.raja.expensetracker.ui.piechart.PieChartCanvas
import com.raja.expensetracker.ui.piechart.PieChartMath
import com.raja.expensetracker.ui.theme.ChartPalette
import com.raja.expensetracker.ui.theme.ExpenseGreen
import com.raja.expensetracker.ui.theme.ExpenseRed
import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Locale

private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
private val monthNames = DateFormatSymbols().shortMonths

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(repository: ExpenseRepository) {
    val viewModel: ReportsViewModel = viewModel(factory = ReportsViewModel.factory(repository))
    val years by viewModel.years.collectAsState()
    val selectedYear by viewModel.selectedYear.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val monthlyTotals by viewModel.monthlyTotals.collectAsState()
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsState()
    val periodTotals by viewModel.periodTotals.collectAsState()

    if (years.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("No data yet. Reports will show up once you have some expenses.", modifier = Modifier.padding(24.dp))
        }
        return
    }

    val slices = PieChartMath.computeSlices(categoryBreakdown)

    // A single flat LazyColumn for the whole screen: nesting another
    // scrollable list (e.g. CategoryBreakdownView's internal LazyColumn)
    // inside this one causes layout overflow, since a scrollable can't be
    // measured against another scrollable's unbounded height.
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(years, key = { it }) { year ->
                    FilterChip(
                        selected = year == selectedYear,
                        onClick = { viewModel.selectYear(year) },
                        label = { Text(year.toString()) }
                    )
                }
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedMonth == null,
                        onClick = { viewModel.selectMonth(null) },
                        label = { Text("All") }
                    )
                }
                items((1..12).toList(), key = { it }) { month ->
                    FilterChip(
                        selected = month == selectedMonth,
                        onClick = { viewModel.selectMonth(month) },
                        label = { Text(monthNames[month - 1]) }
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Spent", style = MaterialTheme.typography.bodySmall)
                        Text(
                            inrFormat.format(periodTotals.debitMinorUnits / 100.0),
                            color = ExpenseRed,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Received", style = MaterialTheme.typography.bodySmall)
                        Text(
                            inrFormat.format(periodTotals.creditMinorUnits / 100.0),
                            color = ExpenseGreen,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        if (selectedMonth == null) {
            items(ReportsMath.zeroFillMonths(monthlyTotals), key = { "month-${it.month}" }) { monthTotal ->
                MonthRow(monthTotal)
            }
        }

        item {
            if (slices.isEmpty()) {
                Text(
                    "No spending yet",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    textAlign = TextAlign.Center
                )
            } else {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
                    PieChartCanvas(
                        data = categoryBreakdown,
                        colors = ChartPalette,
                        modifier = Modifier.size(200.dp)
                    )
                }
            }
        }

        itemsIndexed(slices, key = { _, slice -> "legend-${slice.category}" }) { index, slice ->
            CategoryLegendRow(slice = slice, color = ChartPalette[index % ChartPalette.size])
        }
    }
}

@Composable
private fun MonthRow(monthTotal: MonthlyTotal) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(monthNames[monthTotal.month - 1], style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "-" + inrFormat.format(monthTotal.debitMinorUnits / 100.0),
                color = ExpenseRed,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "+" + inrFormat.format(monthTotal.creditMinorUnits / 100.0),
                color = ExpenseGreen,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
