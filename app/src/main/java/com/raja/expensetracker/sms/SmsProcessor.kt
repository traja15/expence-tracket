package com.raja.expensetracker.sms

import android.content.Context
import com.raja.expensetracker.ExpenseTrackerApp
import com.raja.expensetracker.data.Expense
import com.raja.expensetracker.notification.NotificationHelper

/** Shared by the real [SmsReceiver] and the debug-only test broadcast receiver. */
object SmsProcessor {

    suspend fun process(context: Context, sender: String, body: String) {
        if (!SmsParser.AXIS_SENDER_REGEX.containsMatchIn(sender)) return
        val parsed = SmsParser.parse(body) ?: return

        val app = context.applicationContext as ExpenseTrackerApp
        val id = app.repository.insertExpense(
            Expense(
                amountMinorUnits = parsed.amountMinorUnits,
                type = parsed.type,
                category = null,
                timestamp = System.currentTimeMillis(),
                rawSmsBody = body,
                senderAddress = sender,
                merchant = parsed.merchant
            )
        )
        val suggestedCategories = app.repository.getSuggestedCategories(6)
        NotificationHelper.showCategoryPrompt(context, id, parsed, suggestedCategories)
    }
}
