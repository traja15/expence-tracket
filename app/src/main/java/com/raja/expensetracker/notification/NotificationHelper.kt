package com.raja.expensetracker.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.raja.expensetracker.R
import com.raja.expensetracker.data.TransactionType
import com.raja.expensetracker.sms.ParsedTransaction
import java.text.NumberFormat
import java.util.Locale

object NotificationHelper {

    private val inrFormat: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            NotificationConstants.CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    fun showCategoryPrompt(
        context: Context,
        expenseId: Long,
        parsed: ParsedTransaction,
        topCategories: List<String>
    ) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            return
        }

        val remoteInput = RemoteInput.Builder(NotificationConstants.KEY_CATEGORY_REPLY)
            .setLabel(context.getString(R.string.notification_reply_label))
            .setChoices(topCategories.toTypedArray())
            .build()

        val replyIntent = Intent(context, ReplyReceiver::class.java)
            .setAction(NotificationConstants.ACTION_CATEGORY_REPLY)
            .putExtra(NotificationConstants.EXTRA_EXPENSE_ID, expenseId)

        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            expenseId.toInt(),
            replyIntent,
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val action = NotificationCompat.Action.Builder(
            R.drawable.ic_stat_notification,
            context.getString(R.string.notification_action_add_category),
            replyPendingIntent
        ).addRemoteInput(remoteInput).build()

        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(formatAmountTitle(parsed))
            .setContentText(context.getString(R.string.notification_content_text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(action)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(expenseId.toInt(), notification)
    }

    fun showConfirmation(context: Context, expenseId: Long, category: String) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            return
        }
        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentText(context.getString(R.string.notification_saved_as, category))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setTimeoutAfter(3000)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(expenseId.toInt(), notification)
    }

    private fun formatAmountTitle(parsed: ParsedTransaction): String {
        val amount = inrFormat.format(parsed.amountMinorUnits / 100.0)
        val verb = if (parsed.type == TransactionType.DEBIT) "debited" else "credited"
        return "$amount $verb"
    }
}
