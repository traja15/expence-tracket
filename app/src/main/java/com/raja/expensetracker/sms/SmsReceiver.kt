package com.raja.expensetracker.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.raja.expensetracker.ExpenseTrackerApp
import com.raja.expensetracker.data.Expense
import com.raja.expensetracker.notification.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val sender = messages.firstOrNull()?.originatingAddress ?: return
        if (!SmsParser.AXIS_SENDER_REGEX.containsMatchIn(sender)) return

        val body = messages.joinToString(separator = "") { it.messageBody.orEmpty() }

        val pendingResult = goAsync()
        val app = context.applicationContext as ExpenseTrackerApp
        app.applicationScope.launch(Dispatchers.IO) {
            try {
                val parsed = SmsParser.parse(body) ?: return@launch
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
                val topCategories = app.repository.getTopCategories(6)
                NotificationHelper.showCategoryPrompt(context, id, parsed, topCategories)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
