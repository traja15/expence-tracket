package com.raja.expensetracker.ui.piechart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.raja.expensetracker.data.CategorySpend
import com.raja.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class PieChartViewModel(repository: ExpenseRepository) : ViewModel() {

    val categorySpend: StateFlow<List<CategorySpend>> = repository.getDebitSpendByCategory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        fun factory(repository: ExpenseRepository) = viewModelFactory {
            initializer { PieChartViewModel(repository) }
        }
    }
}
