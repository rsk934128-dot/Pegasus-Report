package com.example.security

import com.example.ui.components.toBengaliDigits
import java.util.concurrent.TimeUnit

object UptimeFormatter {
    fun formatBengali(uptimeMillis: Long): String {
        val safeMs = uptimeMillis.coerceAtLeast(0L)
        val days = TimeUnit.MILLISECONDS.toDays(safeMs).toInt()
        val hours = (TimeUnit.MILLISECONDS.toHours(safeMs) % 24).toInt()
        val minutes = (TimeUnit.MILLISECONDS.toMinutes(safeMs) % 60).toInt()

        return when {
            days > 0 -> "${days.toBengaliDigits()} দিন ${hours.toBengaliDigits()} ঘণ্টা"
            hours > 0 -> "${hours.toBengaliDigits()} ঘণ্টা ${minutes.toBengaliDigits()} মিনিট"
            else -> "${minutes.toBengaliDigits()} মিনিট"
        }
    }
}
