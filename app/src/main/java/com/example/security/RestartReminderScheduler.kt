package com.example.security

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.PreferencesRepository
import com.example.data.ReminderFrequency
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object RestartReminderScheduler {

    const val ACTION_RESTART_REMINDER = "com.aistudio.pegasusreport.kvrxqm.ACTION_RESTART_REMINDER"
    private const val CHANNEL_ID = "pegasus_restart_reminder"
    private const val NOTIFICATION_ID = 4107
    private const val REQUEST_CODE = 7104

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ডিভাইস রিস্টার্ট রিমাইন্ডার",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "র‍্যাম-ভিত্তিক স্পাইওয়্যার ঝুঁকি কমাতে নিয়মিত ফোন রিস্টার্ট করার অনুস্মারক।"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun schedule(context: Context, frequency: ReminderFrequency) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intervalMs = frequency.intervalDays * AlarmManager.INTERVAL_DAY
        val triggerAt = System.currentTimeMillis() + intervalMs

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            intervalMs,
            reminderPendingIntent(context),
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(reminderPendingIntent(context))
    }

    fun showReminderNotification(context: Context, isTest: Boolean = false): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureNotificationChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val title = if (isTest) {
            "পরীক্ষামূলক রিস্টার্ট রিমাইন্ডার"
        } else {
            "ফোন রিস্টার্ট করার সময় হয়েছে"
        }
        val body = "র‍্যাম-ভিত্তিক নজরদারি চিহ্ন দূর করতে সপ্তাহে অন্তত একবার ফোনটি সম্পূর্ণ বন্ধ করে আবার চালু করুন।"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }.isSuccess
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, RestartReminderReceiver::class.java).apply {
            action = ACTION_RESTART_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class RestartReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            RestartReminderScheduler.ACTION_RESTART_REMINDER -> {
                RestartReminderScheduler.showReminderNotification(context, isTest = false)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching {
                        val prefs = PreferencesRepository(context.applicationContext)
                            .preferencesFlow
                            .first()
                        if (prefs.restartReminderEnabled) {
                            val freq = ReminderFrequency.entries
                                .firstOrNull { it.name == prefs.restartReminderFrequency }
                                ?: ReminderFrequency.Weekly
                            RestartReminderScheduler.schedule(context.applicationContext, freq)
                        }
                    }
                    pendingResult.finish()
                }
            }
        }
    }
}
