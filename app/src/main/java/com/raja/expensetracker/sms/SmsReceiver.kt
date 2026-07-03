package com.raja.expensetracker.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.raja.expensetracker.ExpenseTrackerApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val sender = messages.firstOrNull()?.originatingAddress ?: return
        val body = messages.joinToString(separator = "") { it.messageBody.orEmpty() }

        val pendingResult = goAsync()
        val app = context.applicationContext as ExpenseTrackerApp
        app.applicationScope.launch(Dispatchers.IO) {
            try {
                SmsProcessor.process(context, sender, body)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
