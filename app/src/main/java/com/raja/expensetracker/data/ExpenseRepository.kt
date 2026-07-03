package com.raja.expensetracker.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ExpenseRepository(
    private val database: AppDatabase,
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao
) {

    suspend fun insertExpense(expense: Expense): Long = expenseDao.insert(expense)

    suspend fun updateCategory(id: Long, category: String) {
        val trimmed = category.trim()
        expenseDao.updateCategory(id, trimmed)
        categoryDao.insert(Category(name = trimmed, createdAt = System.currentTimeMillis()))
    }

    fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getDebitSpendByCategory(): Flow<List<CategorySpend>> = expenseDao.getDebitSpendByCategory()

    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAll()

    suspend fun addCategory(name: String) {
        categoryDao.insert(Category(name = name.trim(), createdAt = System.currentTimeMillis()))
    }

    suspend fun deleteCategory(id: Long) = categoryDao.delete(id)

    /**
     * Merges usage-frequency ordering (from real expenses) with every declared
     * category, so a brand-new category with zero expenses yet still shows up
     * as a suggestion instead of only appearing after first use.
     */
    suspend fun getSuggestedCategories(limit: Int): List<String> {
        val usedByFrequency = expenseDao.getTopCategories(limit)
        val allDeclared = categoryDao.getAllNames()
        val merged = LinkedHashSet<String>()
        merged.addAll(usedByFrequency)
        merged.addAll(allDeclared)
        return merged.take(limit)
    }

    fun getAvailableYears(): Flow<List<Int>> = expenseDao.getDistinctYears()

    fun getMonthlyTotals(year: Int): Flow<List<MonthlyTotal>> =
        expenseDao.getMonthlyTotalsForYear(year.toString())

    fun getCategoryBreakdown(year: Int, month: Int?): Flow<List<CategorySpend>> =
        expenseDao.getDebitSpendByCategoryForPeriod(year.toString(), month?.let { "%02d".format(it) })

    suspend fun deleteExpenses(ids: Set<Long>) = expenseDao.deleteByIds(ids.toList())

    suspend fun exportSnapshot(): Pair<List<Category>, List<Expense>> =
        categoryDao.getAll().first() to expenseDao.getAllExpenses().first()

    suspend fun replaceAllData(categories: List<Category>, expenses: List<Expense>) {
        database.withTransaction {
            expenseDao.deleteAll()
            categoryDao.deleteAll()
            categoryDao.insertAll(categories)
            expenseDao.insertAll(expenses)
        }
    }
}
