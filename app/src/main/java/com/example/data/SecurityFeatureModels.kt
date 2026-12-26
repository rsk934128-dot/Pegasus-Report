package com.example.data

import androidx.compose.runtime.Immutable

enum class RiskLevel(val label: String) {
    Low("কম ঝুঁকি"),
    Medium("সতর্কতা"),
    High("উচ্চ ঝুঁকি"),
}

@Immutable
data class LinkRiskFinding(
    val title: String,
    val detail: String,
    val points: Int,
)

@Immutable
data class LinkRiskReport(
    val inputPreview: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val findings: List<LinkRiskFinding>,
    val recommendation: String,
    val checkedUrls: List<String>,
)

enum class SensitivePermissionType(val label: String) {
    Camera("ক্যামেরা"),
    Microphone("মাইক্রোফোন"),
    Location("লোকেশন"),
    Sms("এসএমএস"),
    Contacts("কনট্যাক্টস"),
}

@Immutable
data class AppPermissionAuditItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val grantedPermissions: List<SensitivePermissionType>,
    val riskLevel: RiskLevel,
)

@Immutable
data class PermissionAuditSummary(
    val totalScannedApps: Int,
    val appsWithSensitiveAccess: List<AppPermissionAuditItem>,
    val highExposureCount: Int,
    val cameraCount: Int,
    val micCount: Int,
    val locationCount: Int,
)

enum class ReminderFrequency(val label: String, val intervalDays: Int) {
    Every3Days("প্রতি ৩ দিন পর", 3),
    Weekly("সপ্তাহে ১ বার", 7),
    Every2Weeks("১৫ দিন পর", 14),
}

enum class AudioSection(val label: String) {
    Summary("সারসংক্ষেপ"),
    Surveillance("নজরদারি"),
    Controversy("বিতর্ক"),
}

@Immutable
data class AudioBriefingState(
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isUnavailable: Boolean = false,
    val selectedSection: AudioSection = AudioSection.Summary,
    val speechRate: Float = 1.0f,
    val statusMessage: String? = null,
)

@Immutable
data class EmergencyStep(
    val id: String,
    val phaseLabel: String,
    val title: String,
    val description: String,
    val tip: String,
)

@Immutable
data class PhishingScenario(
    val id: String,
    val sender: String,
    val channel: String,
    val timestampLabel: String,
    val messageBody: String,
    val previewLink: String? = null,
    val isPhishing: Boolean,
    val redFlags: List<String>,
    val explanation: String,
)

enum class DefenseSubTab(val label: String) {
    Audit("যাচাই"),
    Tools("টুলস"),
    Checklist("চেকলিস্ট"),
}

@Immutable
data class LinkScanHistoryItem(
    val id: String,
    val text: String,
    val preview: String,
    val riskScore: Int,
    val riskLevel: RiskLevel,
    val timestampLabel: String,
)

@Immutable
data class RestartTrackerState(
    val uptimeMillis: Long = 0L,
    val uptimeLabel: String = "",
    val lastLoggedEpochMs: Long = 0L,
    val streakCount: Int = 0,
    val loggedToday: Boolean = false,
)

enum class ReportSubTab(val label: String) {
    Cases("ঘটনা"),
    Challenge("চ্যালেঞ্জ"),
    Glossary("পরিভাষা"),
}

@Immutable
data class AuditScorePoint(
    val scorePercent: Int,
    val dateLabel: String,
    val epochMs: Long,
)

@Immutable
data class HelpResourceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val uriString: String,
    val isDialAction: Boolean,
)
