package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.CaseCategory
import com.example.data.DefenseSubTab
import com.example.data.LinkRiskReport
import com.example.data.NetworkConnectionStatus
import com.example.data.NetworkMonitorState
import com.example.data.ReminderFrequency
import com.example.security.LinkRiskAnalyzer
import com.example.security.NetworkConnectionSimulator
import com.example.data.ReportSubTab
import com.example.data.RestartTrackerState
import com.example.data.RiskLevel
import com.example.data.SecurityContentData
import com.example.ui.components.InteractiveQuizCard
import com.example.ui.components.LinkRiskCheckerCard
import com.example.ui.components.NetworkMonitorCard
import com.example.ui.components.OnboardingTourDialog
import com.example.ui.components.PhishingChallengeCard
import com.example.ui.components.TransparencyAndSourcesCard
import com.example.ui.components.UrlAnatomyLabCard
import com.example.ui.components.ZeroClickMemoryLabCard
import com.example.ui.screens.DefenseScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.theme.PegasusReportTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xhdpi")
class PegasusComposeUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun onboardingTourDialog_displaysCardAndSkipInvokesOnFinish() {
        var finished = false
        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                OnboardingTourDialog(onFinish = { finished = true })
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("onboarding_tour_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
        composeTestRule.waitForIdle()

        assertTrue(finished)
    }

    @Test
    fun linkRiskCheckerCard_samplePhishingChipShowsHighRiskReport() {
        var input by mutableStateOf("")
        var report by mutableStateOf<LinkRiskReport?>(null)
        var scannedCount by mutableStateOf(0)

        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                LinkRiskCheckerCard(
                    input = input,
                    report = report,
                    totalScannedCount = scannedCount,
                    onInputChange = { input = it },
                    onAnalyze = { overrideText ->
                        val target = overrideText ?: input
                        input = target
                        report = LinkRiskAnalyzer.analyze(target)
                        scannedCount += 1
                    },
                    onClear = {
                        input = ""
                        report = null
                    },
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sample_phishing_chip").performClick()
        composeTestRule.waitForIdle()

        assertEquals(RiskLevel.High, report?.riskLevel)
        composeTestRule.onNodeWithText(RiskLevel.High.label).assertIsDisplayed()
    }

    @Test
    fun phishingChallengeCard_correctGuessShowsFeedbackAndNextButton() {
        var guess by mutableStateOf<Boolean?>(null)
        var score by mutableStateOf(0)
        val firstScenario = SecurityContentData.phishingScenarios.first()

        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    PhishingChallengeCard(
                        scenarioIndex = 0,
                        userGuessIsPhishing = guess,
                        score = score,
                        completed = false,
                        bestScore = 0,
                        onSubmitGuess = { isPhishingGuess ->
                            guess = isPhishingGuess
                            if (isPhishingGuess == firstScenario.isPhishing) {
                                score += 1
                            }
                        },
                        onNext = {},
                        onReset = {},
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("phishing_guess_phishing").performClick()
        composeTestRule.waitForIdle()

        assertEquals(true, guess)
        assertEquals(1, score)
        composeTestRule.onNodeWithText("সঠিক সিদ্ধান্ত!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("phishing_next_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reportScreen_subTabsInvokeCallbackWithExpectedValues() {
        val selectedTabs = mutableListOf<ReportSubTab>()
        var currentTab by mutableStateOf(ReportSubTab.Cases)

        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                ReportScreen(
                    selectedSubTab = currentTab,
                    selectedCategory = CaseCategory.All,
                    showBookmarkedOnly = false,
                    bookmarkedIds = emptySet(),
                    glossaryQuery = "",
                    quizQuestionIndex = 0,
                    selectedQuizOptionIndex = null,
                    quizScore = 0,
                    quizCompleted = false,
                    bestQuizScore = 0,
                    phishingScenarioIndex = 0,
                    phishingUserGuessIsPhishing = null,
                    phishingScore = 0,
                    phishingCompleted = false,
                    bestPhishingScore = 0,
                    onSelectSubTab = {
                        selectedTabs.add(it)
                        currentTab = it
                    },
                    onSelectCategory = {},
                    onToggleBookmarkedOnly = {},
                    onToggleBookmark = {},
                    onGlossaryQueryChange = {},
                    onSelectQuizOption = {},
                    onNextQuizQuestion = {},
                    onResetQuiz = {},
                    onSubmitPhishingGuess = {},
                    onNextPhishingScenario = {},
                    onResetPhishingChallenge = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("report_subtab_challenge").performClick()
        composeTestRule.onNodeWithTag("report_subtab_glossary").performClick()
        composeTestRule.onNodeWithTag("report_subtab_cases").performClick()
        composeTestRule.waitForIdle()

        assertEquals(
            listOf(ReportSubTab.Challenge, ReportSubTab.Glossary, ReportSubTab.Cases),
            selectedTabs,
        )
    }

    @Test
    fun defenseScreen_subTabsInvokeCallbackWithExpectedValues() {
        val selectedTabs = mutableListOf<DefenseSubTab>()
        var currentTab by mutableStateOf(DefenseSubTab.Audit)

        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                DefenseScreen(
                    selectedSubTab = currentTab,
                    deviceAudit = null,
                    auditScoreHistory = emptyList(),
                    isAuditing = false,
                    checkedIds = emptySet(),
                    linkCheckerInput = "",
                    linkRiskReport = null,
                    linksAnalyzedCount = 0,
                    recentLinkScans = emptyList(),
                    scanHistoryLockEnabled = false,
                    isScanHistoryUnlocked = false,
                    permissionAuditSummary = null,
                    isScanningPermissions = false,
                    showSystemAppsInAudit = false,
                    restartReminderEnabled = false,
                    restartReminderFrequency = ReminderFrequency.Weekly,
                    reminderFeedbackMessage = null,
                    restartTracker = RestartTrackerState(
                        uptimeMillis = 3_600_000L,
                        uptimeLabel = "১ ঘণ্টা ০ মিনিট",
                        lastLoggedEpochMs = 0L,
                        streakCount = 0,
                        loggedToday = false,
                    ),
                    completedEmergencyIds = emptySet(),
                    networkMonitor = NetworkMonitorState(
                        trafficSamples = NetworkConnectionSimulator.seedInitialSamples(),
                    ),
                    onSelectSubTab = {
                        selectedTabs.add(it)
                        currentTab = it
                    },
                    onRefreshAudit = {},
                    onExportAuditReport = {},
                    onLogRestartToday = {},
                    onToggleChecklist = {},
                    onLinkInputChange = {},
                    onAnalyzeLink = {},
                    onClearLinkChecker = {},
                    onToggleScanHistoryLock = {},
                    onUnlockScanHistory = {},
                    onSelectHistoryScan = {},
                    onClearScanHistory = {},
                    onRescanPermissions = {},
                    onToggleShowSystemApps = {},
                    onSetReminderEnabled = {},
                    onSelectReminderFrequency = {},
                    onSendTestReminder = {},
                    onToggleEmergencyStep = {},
                    onToggleNetworkMonitor = {},
                    onSelectNetworkScenario = {},
                    onInjectNetworkAnomaly = {},
                    onToggleFilterSuspiciousConnections = {},
                    onToggleExpandNetworkEvent = {},
                    onToggleBlockNetworkEvent = {},
                    onInspectNetworkEndpoint = {},
                    onClearNetworkMonitorLog = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("defense_subtab_tools").performClick()
        composeTestRule.onNodeWithTag("defense_subtab_checklist").performClick()
        composeTestRule.onNodeWithTag("defense_subtab_audit").performClick()
        composeTestRule.waitForIdle()

        assertEquals(
            listOf(DefenseSubTab.Tools, DefenseSubTab.Checklist, DefenseSubTab.Audit),
            selectedTabs,
        )
    }

    @Test
    fun networkMonitorCard_displaysSimulationBannerAndHandlesToggleAndInject() {
        var monitorState by mutableStateOf(
            NetworkMonitorState(
                trafficSamples = NetworkConnectionSimulator.seedInitialSamples(),
            )
        )

        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    NetworkMonitorCard(
                        state = monitorState,
                        onToggleRunning = {
                            monitorState = monitorState.copy(isRunning = !monitorState.isRunning)
                        },
                        onSelectScenario = { scenario ->
                            monitorState = monitorState.copy(scenario = scenario)
                        },
                        onInjectAnomaly = {
                            val event = NetworkConnectionSimulator.injectAnomalyEvent(1, "10:15:00 AM")
                            monitorState = monitorState.copy(
                                events = listOf(event) + monitorState.events,
                                trafficSamples = monitorState.trafficSamples + NetworkConnectionSimulator.toTrafficSample(event),
                                totalInspected = monitorState.totalInspected + 1,
                                flaggedCount = monitorState.flaggedCount + if (event.status == NetworkConnectionStatus.Flagged) 1 else 0,
                                expandedEventId = event.id,
                            )
                        },
                        onToggleFilterSuspicious = {},
                        onToggleExpandEvent = {},
                        onToggleBlockEvent = {},
                        onInspectEndpoint = {},
                        onClearLog = {},
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("network_monitor_simulation_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("network_monitor_toggle_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(monitorState.isRunning)

        composeTestRule.onNodeWithTag("network_monitor_inject_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, monitorState.totalInspected)
        assertEquals(1, monitorState.flaggedCount)
        composeTestRule.onNodeWithText("উচ্চ ঝুঁকি").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun urlAnatomyLabCard_switchesExamplesAndTriggersCheckerCallback() {
        var testedUrl: String? = null
        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    UrlAnatomyLabCard(onTryExampleInChecker = { testedUrl = it })
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("url_example_chip_ex_punycode").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("url_example_try_checker_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("https://safe.example@xn--icloud-login.icu/reset", testedUrl)
    }

    @Test
    fun transparencyAndSourcesCard_displaysMatrixAndResearchSources() {
        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TransparencyAndSourcesCard()
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("transparency_sources_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("research_source_src_amnesty").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun zeroClickMemoryLabCard_stepsAndMitigationToggleUpdateState() {
        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ZeroClickMemoryLabCard()
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("zero_click_memory_lab_card").assertIsDisplayed()
        // Advance to step 4 (index 3) where control flow redirects without mitigation
        composeTestRule.onNodeWithTag("memory_step_chip_4").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("নিয়ন্ত্রণ পরিবর্তিত!").assertIsDisplayed()

        // Enable modern OS mitigation and verify blocked status
        composeTestRule.onNodeWithTag("memory_mitigation_switch").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("সুরক্ষায় প্রতিরোধিত").assertIsDisplayed()

        // Switch to Use-After-Free scenario
        composeTestRule.onNodeWithTag("memory_type_useafterfree").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("RAM হিপ লেআউট (ধারণাগত)").assertIsDisplayed()
    }

    @Test
    fun interactiveQuizCard_filtersByCategoryRevealsHintAndScoresCorrectAnswer() {
        composeTestRule.setContent {
            PegasusReportTheme(darkTheme = true) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    InteractiveQuizCard(
                        bestFullScore = 0,
                        onSaveFullQuizScore = {},
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quiz_category_zeroclick").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // First Zero-Click question is q2 (correctIndex = 1)
        composeTestRule.onNodeWithTag("quiz_hint_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("ইঙ্গিত: ব্যবহারকারীর ক্লিক লাগার বিষয়টি ভেবে দেখুন।").assertIsDisplayed()

        composeTestRule.onNodeWithTag("quiz_option_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("স্কোর: ১").assertIsDisplayed()
        composeTestRule.onNodeWithTag("quiz_next_button").performScrollTo().assertIsDisplayed()
    }
}
