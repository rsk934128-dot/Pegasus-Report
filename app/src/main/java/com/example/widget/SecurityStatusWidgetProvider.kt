package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.security.UptimeFormatter
import com.example.ui.components.toBengaliDigits

class SecurityStatusWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        const val ACTION_SHORTCUT_SCAN_LINK = "com.aistudio.pegasusreport.kvrxqm.SHORTCUT_SCAN_LINK"
        const val ACTION_SHORTCUT_AUDIT = "com.aistudio.pegasusreport.kvrxqm.SHORTCUT_AUDIT"
        private const val WIDGET_PREFS = "pegasus_widget_snapshot"
        private const val KEY_LAST_SCORE = "last_audit_score"

        fun saveLastAuditScoreAndRefresh(context: Context, scorePercent: Int) {
            context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_LAST_SCORE, scorePercent.coerceIn(0, 100))
                .apply()
            refreshAllWidgets(context)
        }

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, SecurityStatusWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { id -> updateWidget(context, manager, id) }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_security_status)
            val uptimeText = UptimeFormatter.formatBengali(SystemClock.elapsedRealtime())
            val lastScore = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                .getInt(KEY_LAST_SCORE, -1)

            views.setTextViewText(R.id.widget_uptime_value, uptimeText)
            views.setTextViewText(
                R.id.widget_status_badge,
                if (lastScore >= 0) "স্কোর: ${lastScore.toBengaliDigits()}%" else "সক্রিয়",
            )
            views.setTextViewText(
                R.id.widget_btn_audit,
                if (lastScore >= 0) "যাচাই (${lastScore.toBengaliDigits()}%)" else "নিরাপত্তা যাচাই",
            )

            val scanIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_SHORTCUT_SCAN_LINK
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val auditIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_SHORTCUT_AUDIT
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            val scanPending = PendingIntent.getActivity(
                context,
                1001,
                scanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val auditPending = PendingIntent.getActivity(
                context,
                1002,
                auditIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            views.setOnClickPendingIntent(R.id.widget_btn_scan, scanPending)
            views.setOnClickPendingIntent(R.id.widget_btn_audit, auditPending)
            views.setOnClickPendingIntent(R.id.widget_root, auditPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
