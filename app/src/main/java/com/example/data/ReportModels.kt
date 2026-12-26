package com.example.data

import androidx.compose.runtime.Immutable

enum class AppTab(val route: String) {
    Overview("overview"),
    Mechanics("mechanics"),
    Defense("defense"),
    Report("report"),
}

enum class SurveillanceIconKey {
    Messages,
    Calls,
    CameraMic,
    Location,
}

@Immutable
data class SurveillanceVector(
    val id: String,
    val title: String,
    val shortSummary: String,
    val detail: String,
    val riskNote: String,
    val mitigation: String,
    val severityLabel: String,
    val iconKey: SurveillanceIconKey,
)

@Immutable
data class EvolutionStage(
    val id: String,
    val yearLabel: String,
    val title: String,
    val mechanismTag: String,
    val summary: String,
    val keyExample: String,
    val userActionRequired: Boolean,
)

enum class AttackMode {
    SpearPhishing,
    ZeroClick,
}

@Immutable
data class AttackFlowStep(
    val index: Int,
    val title: String,
    val shortLabel: String,
    val description: String,
    val badge: String,
)

enum class CheckStatus {
    Safe,
    Warning,
    NeedsAttention,
}

enum class SettingsShortcut {
    Security,
    SystemUpdate,
    DeveloperOptions,
    Privacy,
}

@Immutable
data class DeviceSecurityCheck(
    val id: String,
    val title: String,
    val detectedValue: String,
    val explanation: String,
    val status: CheckStatus,
    val shortcut: SettingsShortcut? = null,
    val actionLabel: String? = null,
)

@Immutable
data class DeviceAuditSummary(
    val scorePercent: Int,
    val safeCount: Int,
    val totalCount: Int,
    val checks: List<DeviceSecurityCheck>,
    val auditedTimestampLabel: String,
)

@Immutable
data class ChecklistItem(
    val id: String,
    val title: String,
    val description: String,
    val priorityLabel: String,
    val reasonFromReport: String,
)

enum class CaseCategory(val label: String) {
    All("সবগুলো"),
    Attack("আক্রমণ"),
    Research("গবেষণা"),
    Action("পদক্ষেপ"),
}

@Immutable
data class CaseItem(
    val id: String,
    val yearBadge: String,
    val title: String,
    val subtitle: String,
    val details: String,
    val category: CaseCategory,
    val impactLabel: String,
)

@Immutable
data class GlossaryTerm(
    val id: String,
    val term: String,
    val englishTerm: String,
    val definition: String,
)

enum class QuizCategory(val label: String) {
    All("সবগুলো"),
    Pegasus("পেগাসাস"),
    ZeroClick("জিরো-ক্লিক"),
    Defense("মোবাইল সুরক্ষা"),
}

enum class QuizDifficulty(val label: String) {
    Easy("সহজ"),
    Medium("মাঝারি"),
    Hard("কঠিন"),
}

@Immutable
data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val category: QuizCategory = QuizCategory.Pegasus,
    val difficulty: QuizDifficulty = QuizDifficulty.Easy,
    val hint: String = "",
)

@Immutable
data class MetricHighlight(
    val value: String,
    val label: String,
    val subLabel: String,
    val accentType: String,
)
