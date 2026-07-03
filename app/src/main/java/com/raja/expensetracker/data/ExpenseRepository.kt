package com.raja.expensetracker.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {

    suspend fun insertExpense(expense: Expense): Long = dao.insert(expense)

    suspend fun updateCategory(id: Long, category: String) = dao.updateCategory(id, category)

    fun getAllExpenses(): Flow<List<Expense>> = dao.getAllExpenses()

    fun getDebitSpendByCategory(): Flow<List<CategorySpend>> = dao.getDebitSpendByCategory()

    suspend fun getTopCategories(limit: Int): List<String> = dao.getTopCategories(limit)
}
