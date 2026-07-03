package com.raja.expensetracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category): Long

    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE ASC")
    fun getAll(): Flow<List<Category>>

    @Query("SELECT name FROM categories ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllNames(): List<String>

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun delete(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<Category>): List<Long>

    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}
