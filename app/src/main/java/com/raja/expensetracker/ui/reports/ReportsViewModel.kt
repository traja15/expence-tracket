package com.raja.expensetracker.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.raja.expensetracker.data.CategorySpend
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.data.MonthlyTotal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PeriodTotal(val debitMinorUnits: Long, val creditMinorUnits: Long)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModel(private val repository: ExpenseRepository) : ViewModel() {

    val years: StateFlow<List<Int>> = repository.getAvailableYears()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedYear = MutableStateFlow<Int?>(null)
    val selectedYear: StateFlow<Int?> = _selectedYear.asStateFlow()

    private val _selectedMonth = MutableStateFlow<Int?>(null)
    val selectedMonth: StateFlow<Int?> = _selectedMonth.asStateFlow()

    val monthlyTotals: StateFlow<List<MonthlyTotal>> = selectedYear.filterNotNull()
        .flatMapLatest { year -> repository.getMonthlyTotals(year) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryBreakdown: StateFlow<List<CategorySpend>> =
        combine(selectedYear.filterNotNull(), selectedMonth) { year, month -> year to month }
            .flatMapLatest { (year, month) -> repository.getCategoryBreakdown(year, month) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val periodTotals: StateFlow<PeriodTotal> = combine(monthlyTotals, selectedMonth) { totals, month ->
        if (month == null) {
            PeriodTotal(totals.sumOf { it.debitMinorUnits }, totals.sumOf { it.creditMinorUnits })
        } else {
            totals.firstOrNull { it.month == month }
                ?.let { PeriodTotal(it.debitMinorUnits, it.creditMinorUnits) }
                ?: PeriodTotal(0, 0)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PeriodTotal(0, 0))

    init {
        viewModelScope.launch {
            years.collect { availableYears ->
                if (_selectedYear.value == null && availableYears.isNotEmpty()) {
                    _selectedYear.value = availableYears.first()
                }
            }
        }
    }

    fun selectYear(year: Int) {
        _selectedYear.value = year
        _selectedMonth.value = null
    }

    fun selectMonth(month: Int?) {
        _selectedMonth.value = month
    }

    companion object {
        fun factory(repository: ExpenseRepository) = viewModelFactory {
            initializer { ReportsViewModel(repository) }
        }
    }
}
