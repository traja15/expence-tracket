package com.raja.expensetracker.ui.expenselist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.raja.expensetracker.data.Expense
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.data.TransactionType
import com.raja.expensetracker.ui.theme.ExpenseGreen
import com.raja.expensetracker.ui.theme.ExpenseRed
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val inrFormat: NumberFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
private val dateFormat = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault())

@Composable
fun ExpenseListScreen(repository: ExpenseRepository) {
    val viewModel: ExpenseListViewModel = viewModel(factory = ExpenseListViewModel.factory(repository))
    val expenses by viewModel.expenses.collectAsState()
    val topCategories by viewModel.topCategories.collectAsState()

    var expenseBeingEdited by remember { mutableStateOf<Expense?>(null) }

    if (expenses.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "No expenses yet. They'll show up here as soon as an Axis Bank SMS arrives.",
                modifier = Modifier.padding(24.dp)
            )
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(expense = expense, onClick = { expenseBeingEdited = expense })
            }
        }
    }

    expenseBeingEdited?.let { expense ->
        CategoryEditSheet(
            expense = expense,
            suggestions = topCategories,
            onDismiss = { expenseBeingEdited = null },
            onSave = { category ->
                viewModel.updateCategory(expense.id, category)
                expenseBeingEdited = null
            }
        )
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.merchant ?: expense.senderAddress,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = dateFormat.format(Date(expense.timestamp)),
                    style = MaterialTheme.typography.bodySmall
                )
                AssistChip(
                    onClick = onClick,
                    label = { Text(expense.category?.ifBlank { "Uncategorized" } ?: "Uncategorized") }
                )
            }
            val isDebit = expense.type == TransactionType.DEBIT
            Text(
                text = (if (isDebit) "-" else "+") + inrFormat.format(expense.amountMinorUnits / 100.0),
                color = if (isDebit) ExpenseRed else ExpenseGreen,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
