package com.raja.expensetracker

import android.app.Application
import com.raja.expensetracker.data.AppDatabase
import com.raja.expensetracker.data.ExpenseRepository
import com.raja.expensetracker.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class ExpenseTrackerApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob())

    val repository: ExpenseRepository by lazy {
        val db = AppDatabase.getInstance(this)
        ExpenseRepository(db, db.expenseDao(), db.categoryDao())
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
