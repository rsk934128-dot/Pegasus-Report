package com.example.ui.viewmodel

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.AttackMode
import com.example.data.AudioBriefingState
import com.example.data.AudioSection
import com.example.data.AuditScorePoint
import com.example.data.CaseCategory
import com.example.data.DefenseSubTab
import com.example.data.DeviceAuditSummary
import com.example.data.DeviceSecurityAuditor
import com.example.data.LinkRiskReport
import com.example.data.LinkScanHistoryItem
import com.example.data.NetworkConnectionEvent
import com.example.data.NetworkConnectionStatus
import com.example.data.NetworkMonitorScenario
import com.example.data.NetworkMonitorState
import com.example.data.PegasusReportData
import com.example.data.PermissionAuditSummary
import com.example.data.PreferencesRepository
import com.example.data.ReminderFrequency
import com.example.data.ReportSubTab
import com.example.data.RestartTrackerState
import com.example.data.SecurityContentData
import com.example.data.SurveillanceVector
import com.example.security.InstalledAppPermissionAuditor
import com.example.security.LinkRiskAnalyzer
import com.example.security.NetworkConnectionSimulator
import com.example.security.ReportAudioPlayer
import com.example.security.RestartReminderScheduler
import com.example.security.UptimeFormatter
import com.example.ui.components.toBengaliDigits
import com.example.widget.SecurityStatusWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ReportUiState(
    val selectedTab: AppTab = AppTab.Overview,
    val selectedDefenseSubTab: DefenseSubTab = DefenseSubTab.Audit,
    val selectedReportSubTab: ReportSubTab = ReportSubTab.Cases,
    val darkThemeEnabled: Boolean = true,
    val readingTextScale: Float = 1.0f,
    val showReadingSettingsSheet: Boolean = false,
    val preferencesLoaded: Boolean = false,
    val hasSeenOnboarding: Boolean = true,
    val showOnboardingReplay: Boolean = false,
    val scanHistoryLockEnabled: Boolean = false,
    val isScanHistoryUnlocked: Boolean = false,
    val auditScoreHistory: List<AuditScorePoint> = emptyList(),
    val selectedVector: SurveillanceVector? = null,
    val selectedEvolutionIndex: Int = 2,
    val attackMode: AttackMode = AttackMode.ZeroClick,
    val attackStepIndex: Int = 0,
    val isSimulatingAttack: Boolean = false,
    val isRamCleared: Boolean = false,
    val deviceAudit: DeviceAuditSummary? = null,
    val isAuditing: Boolean = false,
    val checkedChecklistIds: Set<String> = emptySet(),
    val selectedCaseCategory: CaseCategory = CaseCategory.All,
    val showBookmarkedOnly: Boolean = false,
    val bookmarkedCaseIds: Set<String> = emptySet(),
    val glossaryQuery: String = "",
    val quizQuestionIndex: Int = 0,
    val selectedQuizOptionIndex: Int? = null,
    val quizScore: Int = 0,
    val quizCompleted: Boolean = false,
    val bestQuizScore: Int = 0,
    // Audio narration
    val audioState: AudioBriefingState = AudioBriefingState(),
    // Offline link & SMS checker + history
    val linkCheckerInput: String = "",
    val linkRiskReport: LinkRiskReport? = null,
    val linksAnalyzedCount: Int = 0,
    val recentLinkScans: List<LinkScanHistoryItem> = emptyList(),
    // Installed apps permission audit
    val permissionAuditSummary: PermissionAuditSummary? = null,
    val isScanningPermissions: Boolean = false,
    val showSystemAppsInAudit: Boolean = false,
    // Weekly restart reminder + manual tracker
    val restartReminderEnabled: Boolean = false,
    val restartReminderFrequency: ReminderFrequency = ReminderFrequency.Weekly,
    val reminderFeedbackMessage: String? = null,
    val restartTracker: RestartTrackerState = RestartTrackerState(),
    // Emergency response protocol
    val completedEmergencyIds: Set<String> = emptySet(),
    // Spot-the-phishing challenge
    val phishingScenarioIndex: Int = 0,
    val phishingUserGuessIsPhishing: Boolean? = null,
    val phishingScore: Int = 0,
    val phishingCompleted: Boolean = false,
    val bestPhishingScore: Int = 0,
    // Simulated live background network connection monitor
    val networkMonitor: NetworkMonitorState = NetworkMonitorState(
        trafficSamples = NetworkConnectionSimulator.seedInitialSamples(),
    ),
)

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = PreferencesRepository(application.applicationContext)
    private var attackPlaybackJob: Job? = null
    private var networkMonitorJob: Job? = null
    private var networkTickCounter: Int = 0

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private val audioPlayer = ReportAudioPlayer(
        context = application.applicationContext,
        onReadyChanged = { ready, unavailable, message ->
            _uiState.update { state ->
                state.copy(
                    audioState = state.audioState.copy(
                        isReady = ready,
                        isUnavailable = unavailable,
                        statusMessage = message,
                    )
                )
            }
        },
        onSpeakingChanged = { speaking ->
            _uiState.update { state ->
                state.copy(
                    audioState = state.audioState.copy(isPlaying = speaking)
                )
            }
        },
    )

    init {
        observePreferences()
        refreshDeviceAudit()
        scanInstalledAppPermissions()
        refreshDeviceUptime()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { stored ->
                val freq = ReminderFrequency.entries
                    .firstOrNull { it.name == stored.restartReminderFrequency }
                    ?: ReminderFrequency.Weekly
                val loggedToday = isSameCalendarDay(stored.lastRestartLoggedMs, System.currentTimeMillis())
                _uiState.update { state ->
                    state.copy(
                        checkedChecklistIds = stored.checkedChecklistIds,
                        bookmarkedCaseIds = stored.bookmarkedCaseIds,
                        bestQuizScore = stored.bestQuizScore,
                        darkThemeEnabled = stored.darkThemeEnabled,
                        readingTextScale = stored.readingTextScale,
                        preferencesLoaded = true,
                        hasSeenOnboarding = stored.hasSeenOnboarding,
                        scanHistoryLockEnabled = stored.scanHistoryLockEnabled,
                        auditScoreHistory = stored.auditScoreHistory,
                        restartReminderEnabled = stored.restartReminderEnabled,
                        restartReminderFrequency = freq,
                        completedEmergencyIds = stored.completedEmergencyIds,
                        linksAnalyzedCount = stored.linksAnalyzedCount,
                        recentLinkScans = stored.recentLinkScans,
                        bestPhishingScore = stored.bestPhishingScore,
                        restartTracker = state.restartTracker.copy(
                            lastLoggedEpochMs = stored.lastRestartLoggedMs,
                            streakCount = stored.restartStreakCount,
                            loggedToday = loggedToday,
                        ),
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectDefenseSubTab(subTab: DefenseSubTab) {
        _uiState.update { it.copy(selectedDefenseSubTab = subTab) }
    }

    fun selectReportSubTab(subTab: ReportSubTab) {
        _uiState.update { it.copy(selectedReportSubTab = subTab) }
    }

    fun openShortcutScanLink() {
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Defense,
                selectedDefenseSubTab = DefenseSubTab.Tools,
            )
        }
    }

    fun openShortcutAudit() {
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Defense,
                selectedDefenseSubTab = DefenseSubTab.Audit,
            )
        }
        refreshDeviceAudit()
    }

    fun clearAllLocalData() {
        val context = getApplication<Application>().applicationContext
        RestartReminderScheduler.cancel(context)
        stopNetworkMonitor()
        viewModelScope.launch {
            preferencesRepository.clearAllData()
            _uiState.update { state ->
                state.copy(
                    checkedChecklistIds = emptySet(),
                    completedEmergencyIds = emptySet(),
                    bookmarkedCaseIds = emptySet(),
                    recentLinkScans = emptyList(),
                    linksAnalyzedCount = 0,
                    linkCheckerInput = "",
                    linkRiskReport = null,
                    bestQuizScore = 0,
                    quizScore = 0,
                    quizQuestionIndex = 0,
                    selectedQuizOptionIndex = null,
                    quizCompleted = false,
                    bestPhishingScore = 0,
                    phishingScore = 0,
                    phishingScenarioIndex = 0,
                    phishingUserGuessIsPhishing = null,
                    phishingCompleted = false,
                    restartReminderEnabled = false,
                    restartReminderFrequency = ReminderFrequency.Weekly,
                    reminderFeedbackMessage = "সকল স্থানীয় তথ্য মুছে ফেলা হয়েছে।",
                    restartTracker = state.restartTracker.copy(
                        lastLoggedEpochMs = 0L,
                        streakCount = 0,
                        loggedToday = false,
                    ),
                    readingTextScale = 1.0f,
                    scanHistoryLockEnabled = false,
                    isScanHistoryUnlocked = false,
                    auditScoreHistory = emptyList(),
                    networkMonitor = NetworkMonitorState(
                        trafficSamples = NetworkConnectionSimulator.seedInitialSamples(),
                    ),
                )
            }
        }
    }

    fun finishOnboarding() {
        _uiState.update { it.copy(hasSeenOnboarding = true, showOnboardingReplay = false) }
        viewModelScope.launch {
            preferencesRepository.setHasSeenOnboarding(true)
        }
    }

    fun replayOnboardingTour() {
        _uiState.update { it.copy(showReadingSettingsSheet = false, showOnboardingReplay = true) }
    }

    fun setScanHistoryLockEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(
                scanHistoryLockEnabled = enabled,
                isScanHistoryUnlocked = if (enabled) false else true,
            )
        }
        viewModelScope.launch {
            preferencesRepository.setScanHistoryLockEnabled(enabled)
        }
    }

    fun unlockScanHistoryForSession() {
        _uiState.update { it.copy(isScanHistoryUnlocked = true) }
    }

    fun toggleDarkTheme() {
        val next = !_uiState.value.darkThemeEnabled
        _uiState.update { it.copy(darkThemeEnabled = next) }
        viewModelScope.launch {
            preferencesRepository.setDarkTheme(next)
        }
    }

    fun setShowReadingSettingsSheet(visible: Boolean) {
        _uiState.update { it.copy(showReadingSettingsSheet = visible) }
    }

    fun setReadingTextScale(scale: Float) {
        val clamped = scale.coerceIn(0.90f, 1.25f)
        _uiState.update { it.copy(readingTextScale = clamped) }
        viewModelScope.launch {
            preferencesRepository.setReadingTextScale(clamped)
        }
    }

    fun handleSharedText(rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return
        _uiState.update {
            it.copy(
                selectedTab = AppTab.Defense,
                selectedDefenseSubTab = DefenseSubTab.Tools,
                linkCheckerInput = trimmed,
            )
        }
        analyzeLinkInput(trimmed)
    }

    // Audio narration controls
    fun selectAudioSection(section: AudioSection) {
        val wasPlaying = _uiState.value.audioState.isPlaying
        _uiState.update {
            it.copy(audioState = it.audioState.copy(selectedSection = section))
        }
        if (wasPlaying) {
            audioPlayer.speak(SecurityContentData.audioScriptForSection(section))
        }
    }

    fun toggleAudioPlayback() {
        val audio = _uiState.value.audioState
        if (audio.isPlaying) {
            audioPlayer.stop()
        } else if (audio.isReady) {
            audioPlayer.speak(SecurityContentData.audioScriptForSection(audio.selectedSection))
        }
    }

    fun cycleSpeechRate() {
        val current = _uiState.value.audioState.speechRate
        val next = when {
            current < 0.95f -> 1.0f
            current < 1.15f -> 1.25f
            else -> 0.85f
        }
        audioPlayer.setSpeechRate(next)
        _uiState.update {
            it.copy(audioState = it.audioState.copy(speechRate = next))
        }
    }

    // Surveillance detail sheet
    fun openVectorDetail(vector: SurveillanceVector) {
        _uiState.update { it.copy(selectedVector = vector) }
    }

    fun dismissVectorDetail() {
        _uiState.update { it.copy(selectedVector = null) }
    }

    // Attack mechanics controls
    fun selectEvolutionStage(index: Int) {
        _uiState.update { it.copy(selectedEvolutionIndex = index) }
    }

    fun setAttackMode(mode: AttackMode) {
        stopAttackPlayback()
        _uiState.update {
            it.copy(
                attackMode = mode,
                attackStepIndex = 0,
                isSimulatingAttack = false,
            )
        }
    }

    fun setAttackStep(index: Int) {
        stopAttackPlayback()
        val maxIndex = currentMaxStepIndex()
        _uiState.update {
            it.copy(
                attackStepIndex = index.coerceIn(0, maxIndex),
                isSimulatingAttack = false,
            )
        }
    }

    fun nextAttackStep() {
        stopAttackPlayback()
        val maxIndex = currentMaxStepIndex()
        _uiState.update { state ->
            val next = if (state.attackStepIndex >= maxIndex) 0 else state.attackStepIndex + 1
            state.copy(attackStepIndex = next, isSimulatingAttack = false)
        }
    }

    fun toggleAttackPlayback() {
        if (_uiState.value.isSimulatingAttack) {
            stopAttackPlayback()
            return
        }
        val maxIndex = currentMaxStepIndex()
        _uiState.update { it.copy(isSimulatingAttack = true) }
        attackPlaybackJob = viewModelScope.launch {
            if (_uiState.value.attackStepIndex >= maxIndex) {
                _uiState.update { it.copy(attackStepIndex = 0) }
            }
            while (_uiState.value.attackStepIndex < maxIndex) {
                delay(1600L)
                _uiState.update { state ->
                    state.copy(attackStepIndex = (state.attackStepIndex + 1).coerceAtMost(maxIndex))
                }
            }
            delay(500L)
            _uiState.update { it.copy(isSimulatingAttack = false) }
        }
    }

    private fun stopAttackPlayback() {
        attackPlaybackJob?.cancel()
        attackPlaybackJob = null
        _uiState.update { it.copy(isSimulatingAttack = false) }
    }

    private fun currentMaxStepIndex(): Int {
        return when (_uiState.value.attackMode) {
            AttackMode.SpearPhishing -> PegasusReportData.spearPhishingSteps.lastIndex
            AttackMode.ZeroClick -> PegasusReportData.zeroClickSteps.lastIndex
        }
    }

    fun triggerRamRestartDemo() {
        _uiState.update { it.copy(isRamCleared = !it.isRamCleared) }
    }

    // Real device audit + real uptime
    fun refreshDeviceAudit() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuditing = true) }
            val result = withContext(Dispatchers.Default) {
                DeviceSecurityAuditor.runAudit(getApplication())
            }
            val dateLabel = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date())
            val point = AuditScorePoint(
                scorePercent = result.scorePercent,
                dateLabel = dateLabel,
                epochMs = System.currentTimeMillis(),
            )
            preferencesRepository.recordAuditScoreSnapshot(point)
            runCatching {
                SecurityStatusWidgetProvider.saveLastAuditScoreAndRefresh(
                    getApplication(),
                    result.scorePercent,
                )
            }
            refreshDeviceUptime()
            delay(180L)
            _uiState.update { it.copy(deviceAudit = result, isAuditing = false) }
        }
    }

    private fun refreshDeviceUptime() {
        val uptimeMs = SystemClock.elapsedRealtime()
        val label = UptimeFormatter.formatBengali(uptimeMs)
        _uiState.update {
            it.copy(
                restartTracker = it.restartTracker.copy(
                    uptimeMillis = uptimeMs,
                    uptimeLabel = label,
                )
            )
        }
    }

    fun logRestartToday() {
        viewModelScope.launch {
            val (loggedMs, streak) = preferencesRepository.recordRestartToday(System.currentTimeMillis())
            _uiState.update {
                it.copy(
                    restartTracker = it.restartTracker.copy(
                        lastLoggedEpochMs = loggedMs,
                        streakCount = streak,
                        loggedToday = true,
                    ),
                    reminderFeedbackMessage = "আজকের রিস্টার্ট সংরক্ষিত হয়েছে! ধারাবাহিকতা: ${streak.toBengaliDigits()}।",
                )
            }
        }
    }

    fun buildExportableAuditReport(): String {
        val state = _uiState.value
        val audit = state.deviceAudit
        val perm = state.permissionAuditSummary
        val checkedCount = PegasusReportData.checklistItems.count { it.id in state.checkedChecklistIds }
        val totalChecklist = PegasusReportData.checklistItems.size
        val emergencyCount = SecurityContentData.emergencySteps.count { it.id in state.completedEmergencyIds }
        val dateText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

        return buildString {
            appendLine("পেগাসাস রিপোর্ট — প্রাথমিক ডিভাইস নিরাপত্তা প্রতিবেদন")
            appendLine("তারিখ: $dateText")
            appendLine("────────────────────────")
            if (audit != null) {
                appendLine("নিরাপত্তা স্কোর: ${audit.scorePercent}% (${audit.safeCount}/${audit.totalCount} নিরাপদ)")
                audit.checks.forEach { check ->
                    appendLine("• ${check.title}: ${check.detectedValue}")
                }
            }
            appendLine()
            appendLine("ডিভাইস সচল সময় (Uptime): ${state.restartTracker.uptimeLabel}")
            if (state.restartTracker.streakCount > 0) {
                appendLine("রিস্টার্ট ধারাবাহিকতা: ${state.restartTracker.streakCount}")
            }
            if (perm != null) {
                appendLine("ক্যামেরা/মাইক/লোকেশন অনুমতি: ক্যামেরা ${perm.cameraCount}, মাইক ${perm.micCount}, লোকেশন ${perm.locationCount}")
            }
            appendLine("সুরক্ষা চেকলিস্ট সম্পন্ন: $checkedCount/$totalChecklist")
            appendLine("জরুরি প্রোটোকল সম্পন্ন: $emergencyCount/${SecurityContentData.emergencySteps.size}")
            appendLine("পরীক্ষিত লিংক/বার্তা: ${state.linksAnalyzedCount}")
            appendLine("────────────────────────")
            appendLine("দ্রষ্টব্য: এটি শুধু অ্যান্ড্রয়েডের উন্মুক্ত নিরাপত্তা সেটিংস থেকে তৈরি প্রাথমিক রিপোর্ট। কোনো ব্যক্তিগত তথ্য অন্তর্ভুক্ত নয়।")
        }
    }

    // Offline link & SMS risk checker + history
    fun updateLinkCheckerInput(input: String) {
        _uiState.update { it.copy(linkCheckerInput = input) }
    }

    fun analyzeLinkInput(overrideText: String? = null) {
        val text = (overrideText ?: _uiState.value.linkCheckerInput).trim()
        if (text.isEmpty()) return
        val report = LinkRiskAnalyzer.analyze(text)
        _uiState.update {
            it.copy(
                linkCheckerInput = text,
                linkRiskReport = report,
            )
        }
        val timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val historyItem = LinkScanHistoryItem(
            id = "scan_${System.currentTimeMillis()}",
            text = text,
            preview = report.inputPreview,
            riskScore = report.riskScore,
            riskLevel = report.riskLevel,
            timestampLabel = timestamp,
        )
        viewModelScope.launch {
            preferencesRepository.addLinkScanHistory(historyItem)
        }
    }

    fun openHistoryScan(item: LinkScanHistoryItem) {
        val report = LinkRiskAnalyzer.analyze(item.text)
        _uiState.update {
            it.copy(
                linkCheckerInput = item.text,
                linkRiskReport = report,
            )
        }
    }

    fun clearLinkScanHistory() {
        viewModelScope.launch {
            preferencesRepository.clearLinkScanHistory()
        }
    }

    fun clearLinkChecker() {
        _uiState.update { it.copy(linkCheckerInput = "", linkRiskReport = null) }
    }

    // Installed apps permission audit
    fun scanInstalledAppPermissions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningPermissions = true) }
            val summary = withContext(Dispatchers.IO) {
                InstalledAppPermissionAuditor.audit(getApplication())
            }
            _uiState.update {
                it.copy(
                    permissionAuditSummary = summary,
                    isScanningPermissions = false,
                )
            }
        }
    }

    fun toggleShowSystemAppsInAudit() {
        _uiState.update { it.copy(showSystemAppsInAudit = !it.showSystemAppsInAudit) }
    }

    // Weekly restart reminder scheduling
    fun setRestartReminderEnabled(enabled: Boolean) {
        val context = getApplication<Application>().applicationContext
        val freq = _uiState.value.restartReminderFrequency
        if (enabled) {
            RestartReminderScheduler.schedule(context, freq)
            _uiState.update {
                it.copy(
                    restartReminderEnabled = true,
                    reminderFeedbackMessage = "${freq.label} রিস্টার্ট রিমাইন্ডার সক্রিয় করা হয়েছে।",
                )
            }
        } else {
            RestartReminderScheduler.cancel(context)
            _uiState.update {
                it.copy(
                    restartReminderEnabled = false,
                    reminderFeedbackMessage = "রিস্টার্ট রিমাইন্ডার বন্ধ করা হয়েছে।",
                )
            }
        }
        viewModelScope.launch {
            preferencesRepository.setRestartReminder(enabled, freq)
        }
    }

    fun setRestartReminderFrequency(frequency: ReminderFrequency) {
        val context = getApplication<Application>().applicationContext
        val isEnabled = _uiState.value.restartReminderEnabled
        if (isEnabled) {
            RestartReminderScheduler.schedule(context, frequency)
        }
        _uiState.update {
            it.copy(
                restartReminderFrequency = frequency,
                reminderFeedbackMessage = if (isEnabled) {
                    "সময়সূচি হালনাগাদ: ${frequency.label}।"
                } else {
                    "নির্বাচিত ব্যবধান: ${frequency.label}।"
                },
            )
        }
        viewModelScope.launch {
            preferencesRepository.setRestartReminder(isEnabled, frequency)
        }
    }

    fun sendTestRestartNotification() {
        val context = getApplication<Application>().applicationContext
        val sent = RestartReminderScheduler.showReminderNotification(context, isTest = true)
        _uiState.update {
            it.copy(
                reminderFeedbackMessage = if (sent) {
                    "পরীক্ষামূলক নোটিফিকেশন পাঠানো হয়েছে।"
                } else {
                    "নোটিফিকেশন দেখাতে অনুমতি প্রয়োজন।"
                }
            )
        }
    }

    // Checklists
    fun toggleChecklistItem(itemId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleChecklistItem(itemId)
        }
    }

    fun toggleEmergencyStep(stepId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleEmergencyStep(stepId)
        }
    }

    // Cases & glossary
    fun selectCaseCategory(category: CaseCategory) {
        _uiState.update { it.copy(selectedCaseCategory = category) }
    }

    fun toggleBookmarkedOnly() {
        _uiState.update { it.copy(showBookmarkedOnly = !it.showBookmarkedOnly) }
    }

    fun toggleCaseBookmark(caseId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleCaseBookmark(caseId)
        }
    }

    fun updateGlossaryQuery(query: String) {
        _uiState.update { it.copy(glossaryQuery = query) }
    }

    // Awareness quiz
    fun selectQuizOption(optionIndex: Int) {
        val state = _uiState.value
        if (state.quizCompleted || state.selectedQuizOptionIndex != null) return
        val question = PegasusReportData.quizQuestions[state.quizQuestionIndex]
        val updatedScore = if (optionIndex == question.correctIndex) state.quizScore + 1 else state.quizScore
        _uiState.update {
            it.copy(
                selectedQuizOptionIndex = optionIndex,
                quizScore = updatedScore,
            )
        }
    }

    fun nextQuizQuestion() {
        val state = _uiState.value
        val lastIndex = PegasusReportData.quizQuestions.lastIndex
        if (state.quizQuestionIndex >= lastIndex) {
            _uiState.update { it.copy(quizCompleted = true) }
            viewModelScope.launch {
                preferencesRepository.saveQuizScore(state.quizScore)
            }
        } else {
            _uiState.update {
                it.copy(
                    quizQuestionIndex = it.quizQuestionIndex + 1,
                    selectedQuizOptionIndex = null,
                )
            }
        }
    }

    fun resetQuiz() {
        _uiState.update {
            it.copy(
                quizQuestionIndex = 0,
                selectedQuizOptionIndex = null,
                quizScore = 0,
                quizCompleted = false,
            )
        }
    }

    fun recordQuizBestScore(score: Int) {
        viewModelScope.launch {
            preferencesRepository.saveQuizScore(score)
        }
    }

    // Spot-the-phishing challenge
    fun submitPhishingGuess(guessedPhishing: Boolean) {
        val state = _uiState.value
        if (state.phishingCompleted || state.phishingUserGuessIsPhishing != null) return
        val scenario = SecurityContentData.phishingScenarios[state.phishingScenarioIndex]
        val correct = guessedPhishing == scenario.isPhishing
        _uiState.update {
            it.copy(
                phishingUserGuessIsPhishing = guessedPhishing,
                phishingScore = if (correct) it.phishingScore + 1 else it.phishingScore,
            )
        }
    }

    fun nextPhishingScenario() {
        val state = _uiState.value
        val lastIndex = SecurityContentData.phishingScenarios.lastIndex
        if (state.phishingScenarioIndex >= lastIndex) {
            _uiState.update { it.copy(phishingCompleted = true) }
            viewModelScope.launch {
                preferencesRepository.savePhishingScore(state.phishingScore)
            }
        } else {
            _uiState.update {
                it.copy(
                    phishingScenarioIndex = it.phishingScenarioIndex + 1,
                    phishingUserGuessIsPhishing = null,
                )
            }
        }
    }

    fun resetPhishingChallenge() {
        _uiState.update {
            it.copy(
                phishingScenarioIndex = 0,
                phishingUserGuessIsPhishing = null,
                phishingScore = 0,
                phishingCompleted = false,
            )
        }
    }

    // Simulated live background network connection monitor
    fun toggleNetworkMonitor() {
        if (_uiState.value.networkMonitor.isRunning) {
            stopNetworkMonitor()
        } else {
            startNetworkMonitor()
        }
    }

    private fun startNetworkMonitor() {
        networkMonitorJob?.cancel()
        _uiState.update { state ->
            state.copy(networkMonitor = state.networkMonitor.copy(isRunning = true))
        }
        networkMonitorJob = viewModelScope.launch {
            while (true) {
                emitSimulatedNetworkEvent(injected = false)
                delay(1800L)
            }
        }
    }

    private fun stopNetworkMonitor() {
        networkMonitorJob?.cancel()
        networkMonitorJob = null
        _uiState.update { state ->
            state.copy(networkMonitor = state.networkMonitor.copy(isRunning = false))
        }
    }

    fun setNetworkMonitorScenario(scenario: NetworkMonitorScenario) {
        _uiState.update { state ->
            state.copy(
                networkMonitor = state.networkMonitor.copy(
                    scenario = scenario,
                    latestAlertBanner = null,
                )
            )
        }
    }

    fun injectSimulatedNetworkAnomaly() {
        emitSimulatedNetworkEvent(injected = true)
    }

    private fun emitSimulatedNetworkEvent(injected: Boolean) {
        val timestamp = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        val currentScenario = _uiState.value.networkMonitor.scenario
        val tick = ++networkTickCounter
        val event = if (injected) {
            NetworkConnectionSimulator.injectAnomalyEvent(tickIndex = tick, timestampLabel = timestamp)
        } else {
            NetworkConnectionSimulator.generateSampleEvent(
                scenario = currentScenario,
                tickIndex = tick,
                timestampLabel = timestamp,
            )
        }
        val sample = NetworkConnectionSimulator.toTrafficSample(event)
        _uiState.update { state ->
            val prev = state.networkMonitor
            val updatedEvents = (listOf(event) + prev.events).take(24)
            val updatedSamples = (prev.trafficSamples + sample).takeLast(20)
            val alertBanner = if (event.status == NetworkConnectionStatus.Flagged) {
                "সতর্কতা (সিমুলেশন): ${event.endpoint}:${event.port} এ ঝুঁকিপূর্ণ ব্যাকগ্রাউন্ড সংযোগ শনাক্ত হয়েছে।"
            } else {
                prev.latestAlertBanner
            }
            state.copy(
                networkMonitor = prev.copy(
                    events = updatedEvents,
                    trafficSamples = updatedSamples,
                    totalInspected = prev.totalInspected + 1,
                    suspiciousCount = prev.suspiciousCount + if (event.status == NetworkConnectionStatus.Suspicious) 1 else 0,
                    flaggedCount = prev.flaggedCount + if (event.status == NetworkConnectionStatus.Flagged) 1 else 0,
                    latestAlertBanner = alertBanner,
                    expandedEventId = if (injected) event.id else prev.expandedEventId,
                )
            )
        }
    }

    fun toggleFilterSuspiciousConnections() {
        _uiState.update { state ->
            state.copy(
                networkMonitor = state.networkMonitor.copy(
                    filterSuspiciousOnly = !state.networkMonitor.filterSuspiciousOnly
                )
            )
        }
    }

    fun toggleExpandNetworkEvent(eventId: String) {
        _uiState.update { state ->
            val current = state.networkMonitor.expandedEventId
            state.copy(
                networkMonitor = state.networkMonitor.copy(
                    expandedEventId = if (current == eventId) null else eventId
                )
            )
        }
    }

    fun toggleBlockNetworkEvent(eventId: String) {
        _uiState.update { state ->
            val prev = state.networkMonitor
            val updatedBlocked = if (eventId in prev.blockedIds) {
                prev.blockedIds - eventId
            } else {
                prev.blockedIds + eventId
            }
            state.copy(
                networkMonitor = prev.copy(blockedIds = updatedBlocked)
            )
        }
    }

    fun clearNetworkMonitorLog() {
        _uiState.update { state ->
            state.copy(
                networkMonitor = state.networkMonitor.copy(
                    events = emptyList(),
                    trafficSamples = NetworkConnectionSimulator.seedInitialSamples(),
                    totalInspected = 0,
                    suspiciousCount = 0,
                    flaggedCount = 0,
                    blockedIds = emptySet(),
                    expandedEventId = null,
                    latestAlertBanner = null,
                )
            )
        }
    }

    fun inspectNetworkEndpointInLinkChecker(event: NetworkConnectionEvent) {
        val scheme = if (event.protocol.equals("HTTP", ignoreCase = true) || event.protocol.equals("TCP", ignoreCase = true)) {
            "http"
        } else {
            "https"
        }
        val syntheticUrl = "$scheme://${event.endpoint}:${event.port}"
        analyzeLinkInput(syntheticUrl)
    }

    override fun onCleared() {
        super.onCleared()
        stopAttackPlayback()
        stopNetworkMonitor()
        audioPlayer.release()
    }

    private fun isSameCalendarDay(epochA: Long, epochB: Long): Boolean {
        if (epochA <= 0L) return false
        val calA = Calendar.getInstance().apply { timeInMillis = epochA }
        val calB = Calendar.getInstance().apply { timeInMillis = epochB }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }
}
