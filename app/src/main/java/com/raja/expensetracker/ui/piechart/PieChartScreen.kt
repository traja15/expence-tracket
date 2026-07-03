package com.raja.expensetracker.ui.piechart

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raja.expensetracker.data.ExpenseRepository

@Composable
fun PieChartScreen(repository: ExpenseRepository) {
    val viewModel: PieChartViewModel = viewModel(factory = PieChartViewModel.factory(repository))
    val categorySpend by viewModel.categorySpend.collectAsState()

    CategoryBreakdownView(
        data = categorySpend,
        modifier = Modifier.fillMaxSize().padding(16.dp)
    )
}
