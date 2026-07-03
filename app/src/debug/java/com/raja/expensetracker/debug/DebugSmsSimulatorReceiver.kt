package com.raja.expensetracker.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.raja.expensetracker.ExpenseTrackerApp
import com.raja.expensetracker.sms.SmsProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Debug-build-only test hook. Real devices refuse to let anything but the
 * telephony stack send android.provider.Telephony.SMS_RECEIVED, so this lets
 * `adb shell am broadcast` exercise the same parse -> save -> notify pipeline
 * without a real SMS. Lives in src/debug, never compiled into release builds.
 */
class DebugSmsSimulatorReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SIMULATE_SMS) return
        val sender = intent.getStringExtra(EXTRA_SENDER) ?: "AD-AXISBK"
        val body = intent.getStringExtra(EXTRA_BODY) ?: return
        val timestamp = intent.getLongExtra(EXTRA_TIMESTAMP, System.currentTimeMillis())

        val pendingResult = goAsync()
        val app = context.applicationContext as ExpenseTrackerApp
        app.applicationScope.launch(Dispatchers.IO) {
            try {
                SmsProcessor.process(context, sender, body, timestamp)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_SIMULATE_SMS = "com.raja.expensetracker.DEBUG_SIMULATE_SMS"
        const val EXTRA_SENDER = "sender"
        const val EXTRA_BODY = "body"
        const val EXTRA_TIMESTAMP = "timestamp"
    }
}
