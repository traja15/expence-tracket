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

    @Query(
        """
        SELECT DISTINCT CAST(strftime('%Y', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) AS year
        FROM expenses
        ORDER BY year DESC
        """
    )
    fun getDistinctYears(): Flow<List<Int>>

    @Query(
        """
        SELECT CAST(strftime('%m', timestamp / 1000, 'unixepoch', 'localtime') AS INTEGER) AS month,
               SUM(CASE WHEN type = 'DEBIT' THEN amountMinorUnits ELSE 0 END) AS debitMinorUnits,
               SUM(CASE WHEN type = 'CREDIT' THEN amountMinorUnits ELSE 0 END) AS creditMinorUnits
        FROM expenses
        WHERE strftime('%Y', timestamp / 1000, 'unixepoch', 'localtime') = :year
        GROUP BY month
        ORDER BY month
        """
    )
    fun getMonthlyTotalsForYear(year: String): Flow<List<MonthlyTotal>>

    @Query(
        """
        SELECT COALESCE(NULLIF(TRIM(category), ''), 'Uncategorized') AS category,
               SUM(amountMinorUnits) AS totalAmountMinorUnits
        FROM expenses
        WHERE type = 'DEBIT'
          AND strftime('%Y', timestamp / 1000, 'unixepoch', 'localtime') = :year
          AND (:month IS NULL OR strftime('%m', timestamp / 1000, 'unixepoch', 'localtime') = :month)
        GROUP BY category
        ORDER BY totalAmountMinorUnits DESC
        """
    )
    fun getDebitSpendByCategoryForPeriod(year: String, month: String?): Flow<List<CategorySpend>>

    @Query("DELETE FROM expenses WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Insert
    suspend fun insertAll(expenses: List<Expense>): List<Long>

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}
