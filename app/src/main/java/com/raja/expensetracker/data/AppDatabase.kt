package com.raja.expensetracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Expense::class, Category::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "expense-tracker.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(SeedDefaultCategoriesCallback)
                    .build()
                    .also { instance = it }
            }
    }

    /**
     * Seeds on [onOpen] rather than [onCreate]: onCreate only fires for a
     * brand-new database file, but a destructive-migration fallback recreates
     * the schema on an *existing* file via onUpgrade, which never calls
     * onCreate. onOpen fires every time regardless of path, so it's checked
     * for emptiness to stay idempotent instead.
     */
    private object SeedDefaultCategoriesCallback : Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            val isEmpty = db.query("SELECT COUNT(*) FROM categories").use {
                it.moveToFirst() && it.getInt(0) == 0
            }
            if (isEmpty) {
                val now = System.currentTimeMillis()
                DefaultCategories.NAMES.forEach { name ->
                    db.execSQL("INSERT INTO categories (name, createdAt) VALUES (?, ?)", arrayOf<Any>(name, now))
                }
            }
        }
    }
}
