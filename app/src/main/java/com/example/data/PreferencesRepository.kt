package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Context.reportDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pegasus_report_prefs"
)

data class StoredPreferences(
    val checkedChecklistIds: Set<String> = emptySet(),
    val bookmarkedCaseIds: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val darkThemeEnabled: Boolean = true,
    val restartReminderEnabled: Boolean = false,
    val restartReminderFrequency: String = ReminderFrequency.Weekly.name,
    val completedEmergencyIds: Set<String> = emptySet(),
    val linksAnalyzedCount: Int = 0,
    val bestPhishingScore: Int = 0,
    val recentLinkScans: List<LinkScanHistoryItem> = emptyList(),
    val lastRestartLoggedMs: Long = 0L,
    val restartStreakCount: Int = 0,
    val readingTextScale: Float = 1.0f,
    val hasSeenOnboarding: Boolean = false,
    val scanHistoryLockEnabled: Boolean = false,
    val auditScoreHistory: List<AuditScorePoint> = emptyList(),
    val lastAuditScore: Int = -1,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val CHECKLIST_IDS = stringSetPreferencesKey("checked_checklist_ids")
        val BOOKMARKED_CASE_IDS = stringSetPreferencesKey("bookmarked_case_ids")
        val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        val RESTART_REMINDER_ENABLED = booleanPreferencesKey("restart_reminder_enabled")
        val RESTART_REMINDER_FREQUENCY = stringPreferencesKey("restart_reminder_frequency")
        val EMERGENCY_IDS = stringSetPreferencesKey("completed_emergency_ids")
        val LINKS_ANALYZED_COUNT = intPreferencesKey("links_analyzed_count")
        val BEST_PHISHING_SCORE = intPreferencesKey("best_phishing_score")
        val LINK_SCAN_HISTORY_JSON = stringPreferencesKey("link_scan_history_json")
        val LAST_RESTART_LOGGED_MS = longPreferencesKey("last_restart_logged_ms")
        val RESTART_STREAK_COUNT = intPreferencesKey("restart_streak_count")
        val READING_TEXT_SCALE = floatPreferencesKey("reading_text_scale")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val SCAN_HISTORY_LOCK_ENABLED = booleanPreferencesKey("scan_history_lock_enabled")
        val AUDIT_SCORE_HISTORY_JSON = stringPreferencesKey("audit_score_history_json")
        val LAST_AUDIT_SCORE = intPreferencesKey("last_audit_score")
    }

    val preferencesFlow: Flow<StoredPreferences> = context.reportDataStore.data.map { prefs ->
        StoredPreferences(
            checkedChecklistIds = prefs[Keys.CHECKLIST_IDS] ?: emptySet(),
            bookmarkedCaseIds = prefs[Keys.BOOKMARKED_CASE_IDS] ?: emptySet(),
            bestQuizScore = prefs[Keys.BEST_QUIZ_SCORE] ?: 0,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            restartReminderEnabled = prefs[Keys.RESTART_REMINDER_ENABLED] ?: false,
            restartReminderFrequency = prefs[Keys.RESTART_REMINDER_FREQUENCY] ?: ReminderFrequency.Weekly.name,
            completedEmergencyIds = prefs[Keys.EMERGENCY_IDS] ?: emptySet(),
            linksAnalyzedCount = prefs[Keys.LINKS_ANALYZED_COUNT] ?: 0,
            bestPhishingScore = prefs[Keys.BEST_PHISHING_SCORE] ?: 0,
            recentLinkScans = decodeHistory(prefs[Keys.LINK_SCAN_HISTORY_JSON]),
            lastRestartLoggedMs = prefs[Keys.LAST_RESTART_LOGGED_MS] ?: 0L,
            restartStreakCount = prefs[Keys.RESTART_STREAK_COUNT] ?: 0,
            readingTextScale = (prefs[Keys.READING_TEXT_SCALE] ?: 1.0f).coerceIn(0.90f, 1.25f),
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
            scanHistoryLockEnabled = prefs[Keys.SCAN_HISTORY_LOCK_ENABLED] ?: false,
            auditScoreHistory = decodeScoreHistory(prefs[Keys.AUDIT_SCORE_HISTORY_JSON]),
            lastAuditScore = prefs[Keys.LAST_AUDIT_SCORE] ?: -1,
        )
    }

    suspend fun toggleChecklistItem(itemId: String) {
        context.reportDataStore.edit { prefs ->
            val current = prefs[Keys.CHECKLIST_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(itemId)) {
                current.remove(itemId)
            }
            prefs[Keys.CHECKLIST_IDS] = current
        }
    }

    suspend fun toggleEmergencyStep(stepId: String) {
        context.reportDataStore.edit { prefs ->
            val current = prefs[Keys.EMERGENCY_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(stepId)) {
                current.remove(stepId)
            }
            prefs[Keys.EMERGENCY_IDS] = current
        }
    }

    suspend fun toggleCaseBookmark(caseId: String) {
        context.reportDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_CASE_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(caseId)) {
                current.remove(caseId)
            }
            prefs[Keys.BOOKMARKED_CASE_IDS] = current
        }
    }

    suspend fun saveQuizScore(score: Int) {
        context.reportDataStore.edit { prefs ->
            val existing = prefs[Keys.BEST_QUIZ_SCORE] ?: 0
            if (score > existing) {
                prefs[Keys.BEST_QUIZ_SCORE] = score
            }
        }
    }

    suspend fun savePhishingScore(score: Int) {
        context.reportDataStore.edit { prefs ->
            val existing = prefs[Keys.BEST_PHISHING_SCORE] ?: 0
            if (score > existing) {
                prefs[Keys.BEST_PHISHING_SCORE] = score
            }
        }
    }

    suspend fun addLinkScanHistory(item: LinkScanHistoryItem) {
        context.reportDataStore.edit { prefs ->
            val count = prefs[Keys.LINKS_ANALYZED_COUNT] ?: 0
            prefs[Keys.LINKS_ANALYZED_COUNT] = count + 1
            val current = decodeHistory(prefs[Keys.LINK_SCAN_HISTORY_JSON]).toMutableList()
            current.removeAll { it.text == item.text }
            current.add(0, item)
            prefs[Keys.LINK_SCAN_HISTORY_JSON] = encodeHistory(current.take(MAX_HISTORY_ITEMS))
        }
    }

    suspend fun clearLinkScanHistory() {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.LINK_SCAN_HISTORY_JSON] = "[]"
        }
    }

    suspend fun recordAuditScoreSnapshot(point: AuditScorePoint) {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.LAST_AUDIT_SCORE] = point.scorePercent
            val current = decodeScoreHistory(prefs[Keys.AUDIT_SCORE_HISTORY_JSON]).toMutableList()
            current.add(point)
            prefs[Keys.AUDIT_SCORE_HISTORY_JSON] = encodeScoreHistory(current.takeLast(MAX_SCORE_POINTS))
        }
    }

    suspend fun recordRestartToday(nowMs: Long): Pair<Long, Int> {
        var result = nowMs to 1
        context.reportDataStore.edit { prefs ->
            val lastMs = prefs[Keys.LAST_RESTART_LOGGED_MS] ?: 0L
            val prevStreak = prefs[Keys.RESTART_STREAK_COUNT] ?: 0
            val diffDays = if (lastMs > 0L) TimeUnit.MILLISECONDS.toDays(nowMs - lastMs) else Long.MAX_VALUE

            val nextStreak = when {
                lastMs == 0L -> 1
                diffDays == 0L -> prevStreak.coerceAtLeast(1)
                diffDays <= 10L -> prevStreak + 1
                else -> 1
            }
            prefs[Keys.LAST_RESTART_LOGGED_MS] = nowMs
            prefs[Keys.RESTART_STREAK_COUNT] = nextStreak
            result = nowMs to nextStreak
        }
        return result
    }

    suspend fun setRestartReminder(enabled: Boolean, frequency: ReminderFrequency) {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.RESTART_REMINDER_ENABLED] = enabled
            prefs[Keys.RESTART_REMINDER_FREQUENCY] = frequency.name
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    suspend fun setReadingTextScale(scale: Float) {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.READING_TEXT_SCALE] = scale.coerceIn(0.90f, 1.25f)
        }
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_ONBOARDING] = seen
        }
    }

    suspend fun setScanHistoryLockEnabled(enabled: Boolean) {
        context.reportDataStore.edit { prefs ->
            prefs[Keys.SCAN_HISTORY_LOCK_ENABLED] = enabled
        }
    }

    suspend fun clearAllData() {
        context.reportDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun encodeHistory(items: List<LinkScanHistoryItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("text", item.text)
                .put("preview", item.preview)
                .put("score", item.riskScore)
                .put("level", item.riskLevel.name)
                .put("time", item.timestampLabel)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeHistory(json: String?): List<LinkScanHistoryItem> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val levelName = obj.optString("level", RiskLevel.Low.name)
                    val level = RiskLevel.entries.firstOrNull { it.name == levelName } ?: RiskLevel.Low
                    add(
                        LinkScanHistoryItem(
                            id = obj.optString("id", "$i"),
                            text = obj.optString("text", ""),
                            preview = obj.optString("preview", ""),
                            riskScore = obj.optInt("score", 0),
                            riskLevel = level,
                            timestampLabel = obj.optString("time", ""),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeScoreHistory(items: List<AuditScorePoint>): String {
        val array = JSONArray()
        items.forEach { p ->
            val obj = JSONObject()
                .put("score", p.scorePercent)
                .put("date", p.dateLabel)
                .put("ms", p.epochMs)
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeScoreHistory(json: String?): List<AuditScorePoint> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        AuditScorePoint(
                            scorePercent = obj.optInt("score", 0),
                            dateLabel = obj.optString("date", ""),
                            epochMs = obj.optLong("ms", 0L),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val MAX_HISTORY_ITEMS = 10
        private const val MAX_SCORE_POINTS = 12
    }
}
