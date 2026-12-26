package com.example.data

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Performs read-only, zero-permission Android security posture checks
 * grounded in real device system telemetry.
 */
object DeviceSecurityAuditor {

    fun runAudit(context: Context): DeviceAuditSummary {
        val checks = mutableListOf<DeviceSecurityCheck>()

        // 1. Android OS version check
        val sdkInt = Build.VERSION.SDK_INT
        val release = Build.VERSION.RELEASE ?: "অজানা"
        val osStatus = when {
            sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> CheckStatus.Safe
            sdkInt >= Build.VERSION_CODES.S -> CheckStatus.Warning
            else -> CheckStatus.NeedsAttention
        }
        checks += DeviceSecurityCheck(
            id = "os_version",
            title = "অ্যান্ড্রয়েড সংস্করণ",
            detectedValue = "Android $release (API $sdkInt)",
            explanation = when (osStatus) {
                CheckStatus.Safe -> "আধুনিক অ্যান্ড্রয়েড সংস্করণে শক্তিশালী সিস্টেম স্যান্ডবক্স ও পারমিশন সুরক্ষা সক্রিয় আছে।"
                CheckStatus.Warning -> "তুলনামূলকভাবে গ্রহণযোগ্য সংস্করণ, তবে নতুন ওএস আপডেটে অতিরিক্ত জিরো-ডে সুরক্ষা থাকে।"
                CheckStatus.NeedsAttention -> "পুরোনো সংস্করণে অজানা দুর্বলতার ঝুঁকি বেশি; সম্ভব হলে ওএস আপডেট করুন।"
            },
            status = osStatus,
            shortcut = SettingsShortcut.SystemUpdate,
            actionLabel = "আপডেট দেখুন",
        )

        // 2. Security patch level age check
        val patchString = Build.VERSION.SECURITY_PATCH
        val patchAgeDays = parsePatchAgeDays(patchString)
        val patchStatus = when {
            patchAgeDays == null -> CheckStatus.Warning
            patchAgeDays <= 90 -> CheckStatus.Safe
            patchAgeDays <= 180 -> CheckStatus.Warning
            else -> CheckStatus.NeedsAttention
        }
        val patchValue = if (patchString.isNullOrBlank()) {
            "তথ্য পাওয়া যায়নি"
        } else {
            val ageText = patchAgeDays?.let { " ($it দিন আগে)" }.orEmpty()
            "$patchString$ageText"
        }
        checks += DeviceSecurityCheck(
            id = "security_patch",
            title = "সিকিউরিটি প্যাচ স্তর",
            detectedValue = patchValue,
            explanation = when (patchStatus) {
                CheckStatus.Safe -> "সাম্প্রতিক নিরাপত্তা প্যাচ ইনস্টল আছে, যা জানা দুর্বলতাগুলো বন্ধ রাখে।"
                CheckStatus.Warning -> "সিকিউরিটি প্যাচ কিছুটা পুরোনো; নতুন আপডেট এসেছে কি না যাচাই করুন।"
                CheckStatus.NeedsAttention -> "দীর্ঘদিন ধরে প্যাচ আপডেট হয়নি; জিরো-ডে বাগ থেকে সুরক্ষায় আপডেট অত্যন্ত জরুরি।"
            },
            status = patchStatus,
            shortcut = SettingsShortcut.SystemUpdate,
            actionLabel = "প্যাচ যাচাই",
        )

        // 3. Screen lock security check
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isDeviceSecure = keyguardManager?.isDeviceSecure == true
        checks += DeviceSecurityCheck(
            id = "screen_lock",
            title = "স্ক্রিন লক সুরক্ষা",
            detectedValue = if (isDeviceSecure) "পিন/প্যাটার্ন/বায়োমেট্রিক চালু" else "নিরাপদ লক বন্ধ",
            explanation = if (isDeviceSecure) {
                "আপনার ডিভাইসে অননুমোদিত প্রবেশ ঠেকাতে সুরক্ষিত স্ক্রিন লক চালু রয়েছে।"
            } else {
                "কোনো নিরাপদ স্ক্রিন লক নেই; দ্রুত পিন, পাসওয়ার্ড বা বায়োমেট্রিক লক চালু করুন।"
            },
            status = if (isDeviceSecure) CheckStatus.Safe else CheckStatus.NeedsAttention,
            shortcut = SettingsShortcut.Security,
            actionLabel = "লক সেটিংস",
        )

        // 4. ADB / USB Debugging check
        val adbEnabled = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)
        checks += DeviceSecurityCheck(
            id = "adb_debug",
            title = "ইউএসবি ডিবাগিং (ADB)",
            detectedValue = if (adbEnabled) "চালু আছে" else "বন্ধ আছে",
            explanation = if (adbEnabled) {
                "USB Debugging চালু থাকলে বাহ্যিক ডিভাইস থেকে সংবেদনশীল অ্যাক্সেস সহজ হতে পারে। প্রয়োজন না থাকলে বন্ধ রাখুন।"
            } else {
                "USB Debugging বন্ধ আছে, যা ফিজিক্যাল ও বাহ্যিক আক্রমণের ঝুঁকি কমায়।"
            },
            status = if (adbEnabled) CheckStatus.NeedsAttention else CheckStatus.Safe,
            shortcut = if (adbEnabled) SettingsShortcut.DeveloperOptions else null,
            actionLabel = if (adbEnabled) "বন্ধ করুন" else null,
        )

        // 5. Developer Options check
        val devEnabled = runCatching {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0,
            ) == 1
        }.getOrDefault(false)
        checks += DeviceSecurityCheck(
            id = "dev_options",
            title = "ডেভেলপার অপশন",
            detectedValue = if (devEnabled) "সক্রিয়" else "নিষ্ক্রিয়",
            explanation = if (devEnabled) {
                "সাধারণ ব্যবহারকারীদের জন্য ডেভেলপার অপশন বন্ধ রাখা অধিক নিরাপদ।"
            } else {
                "ডেভেলপার অপশন নিষ্ক্রিয় থাকায় অতিরিক্ত সিস্টেম ঝুঁকি কম।"
            },
            status = if (devEnabled) CheckStatus.Warning else CheckStatus.Safe,
            shortcut = if (devEnabled) SettingsShortcut.DeveloperOptions else null,
            actionLabel = if (devEnabled) "দেখুন" else null,
        )

        // 6. Build signature tags (read-only indicator)
        val buildTags = Build.TAGS.orEmpty()
        val hasTestKeys = buildTags.contains("test-keys", ignoreCase = true)
        checks += DeviceSecurityCheck(
            id = "build_keys",
            title = "সিস্টেম বিল্ড সিগনেচার",
            detectedValue = if (hasTestKeys) "test-keys শনাক্ত" else "release-keys (স্বাভাবিক)",
            explanation = if (hasTestKeys) {
                "এই ডিভাইসে স্ট্যান্ডার্ড রিলিজ-কির পরিবর্তে টেস্ট-কি দেখা যাচ্ছে, যা কাস্টম রম বা রুট করা সিস্টেমের ইঙ্গিত হতে পারে।"
            } else {
                "ডিভাইসটি নির্মাতার অফিশিয়াল রিলিজ-কি দিয়ে সাইন করা রয়েছে।"
            },
            status = if (hasTestKeys) CheckStatus.Warning else CheckStatus.Safe,
        )

        val safeCount = checks.count { it.status == CheckStatus.Safe }
        val weightedPoints = checks.sumOf {
            when (it.status) {
                CheckStatus.Safe -> 100
                CheckStatus.Warning -> 60
                CheckStatus.NeedsAttention -> 15
            }
        }
        val scorePercent = if (checks.isNotEmpty()) weightedPoints / checks.size else 0
        val timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

        return DeviceAuditSummary(
            scorePercent = scorePercent,
            safeCount = safeCount,
            totalCount = checks.size,
            checks = checks,
            auditedTimestampLabel = timestamp,
        )
    }

    private fun parsePatchAgeDays(patchDate: String?): Long? {
        if (patchDate.isNullOrBlank()) return null
        return runCatching {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = formatter.parse(patchDate) ?: return null
            val diffMillis = System.currentTimeMillis() - parsed.time
            if (diffMillis < 0L) 0L else TimeUnit.MILLISECONDS.toDays(diffMillis)
        }.getOrNull()
    }
}
