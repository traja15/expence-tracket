package com.raja.expensetracker.ui.expenselist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.raja.expensetracker.data.Expense
import com.raja.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExpenseListViewModel(private val repository: ExpenseRepository) : ViewModel() {

    val expenses: StateFlow<List<Expense>> = repository.getAllExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _topCategories = MutableStateFlow<List<String>>(emptyList())
    val topCategories: StateFlow<List<String>> = _topCategories.asStateFlow()

    init {
        refreshTopCategories()
    }

    private fun refreshTopCategories() {
        viewModelScope.launch {
            _topCategories.value = repository.getSuggestedCategories(8)
        }
    }

    fun updateCategory(id: Long, category: String) {
        viewModelScope.launch {
            repository.updateCategory(id, category)
            refreshTopCategories()
        }
    }

    companion object {
        fun factory(repository: ExpenseRepository) = viewModelFactory {
            initializer { ExpenseListViewModel(repository) }
        }
    }
}
