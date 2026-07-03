package com.raja.expensetracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insert(expense: Expense): Long

    @Query("UPDATE expenses SET category = :category WHERE id = :id")
    suspend fun updateCategory(id: Long, category: String)

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query(
        """
        SELECT COALESCE(NULLIF(TRIM(category), ''), 'Uncategorized') AS category,
               SUM(amountMinorUnits) AS totalAmountMinorUnits
        FROM expenses
        WHERE type = 'DEBIT'
        GROUP BY category
        ORDER BY totalAmountMinorUnits DESC
        """
    )
    fun getDebitSpendByCategory(): Flow<List<CategorySpend>>

    @Query(
        """
        SELECT category FROM expenses
        WHERE category IS NOT NULL AND TRIM(category) != ''
        GROUP BY category
        ORDER BY COUNT(*) DESC, MAX(timestamp) DESC
        LIMIT :limit
        """
    )
    suspend fun getTopCategories(limit: Int): List<String>
}
