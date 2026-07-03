package com.raja.expensetracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.raja.expensetracker.ExpenseTrackerApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReplyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != NotificationConstants.ACTION_CATEGORY_REPLY) return

        val expenseId = intent.getLongExtra(NotificationConstants.EXTRA_EXPENSE_ID, -1L)
        val category = RemoteInput.getResultsFromIntent(intent)
            ?.getCharSequence(NotificationConstants.KEY_CATEGORY_REPLY)
            ?.toString()
            ?.trim()

        if (expenseId == -1L || category.isNullOrBlank()) return

        val pendingResult = goAsync()
        val app = context.applicationContext as ExpenseTrackerApp
        app.applicationScope.launch(Dispatchers.IO) {
            try {
                app.repository.updateCategory(expenseId, category)
                NotificationHelper.showConfirmation(context, expenseId, category)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
