package com.raja.expensetracker.ui.manage

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageExpensesScreen(repository: ExpenseRepository, onBack: () -> Unit) {
    val viewModel: ManageExpensesViewModel = viewModel(factory = ManageExpensesViewModel.factory(repository))
    val expenses by viewModel.expenses.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (selectedIds.isEmpty()) "Manage Expenses" else "${selectedIds.size} selected")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (expenses.isNotEmpty()) {
                        TextButton(onClick = {
                            if (selectedIds.size == expenses.size) viewModel.clearSelection() else viewModel.selectAll()
                        }) {
                            Text(if (selectedIds.size == expenses.size) "Clear" else "Select all")
                        }
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        enabled = selectedIds.isNotEmpty()
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete selected")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (expenses.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("No expenses to manage.", modifier = Modifier.padding(24.dp))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                items(expenses, key = { it.id }) { expense ->
                    SelectableExpenseRow(
                        expense = expense,
                        selected = expense.id in selectedIds,
                        onToggle = { viewModel.toggleSelection(expense.id) }
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${selectedIds.size} ${if (selectedIds.size == 1) "expense" else "expenses"}?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSelected()
                    showDeleteConfirm = false
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SelectableExpenseRow(expense: Expense, selected: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = selected, onCheckedChange = { onToggle() })
        Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
            Text(expense.merchant ?: expense.senderAddress, style = MaterialTheme.typography.bodyLarge)
            Text(dateFormat.format(Date(expense.timestamp)), style = MaterialTheme.typography.bodySmall)
        }
        val isDebit = expense.type == TransactionType.DEBIT
        Text(
            text = (if (isDebit) "-" else "+") + inrFormat.format(expense.amountMinorUnits / 100.0),
            color = if (isDebit) ExpenseRed else ExpenseGreen,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
