package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TextSnippet
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.data.PegasusReportData
import com.example.security.SafetyCardExporter
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.OnboardingTourDialog
import com.example.ui.components.ReadingSettingsSheetContent
import com.example.ui.screens.DefenseScreen
import com.example.ui.screens.MechanicsScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.theme.PegasusReportTheme
import com.example.ui.viewmodel.ReportViewModel
import com.example.widget.SecurityStatusWidgetProvider

class MainActivity : ComponentActivity() {

    private val viewModel: ReportViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consumeShareIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val baseDensity = LocalDensity.current
            val scaledDensity = Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * uiState.readingTextScale,
            )

            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                PegasusReportTheme(darkTheme = uiState.darkThemeEnabled) {
                    PegasusReportApp(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeShareIntent(intent)
    }

    private fun consumeShareIntent(intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_SEND -> {
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedText.isNullOrBlank()) {
                        viewModel.handleSharedText(sharedText)
                        intent.action = Intent.ACTION_MAIN
                    }
                }
            }
            SecurityStatusWidgetProvider.ACTION_SHORTCUT_SCAN_LINK -> {
                viewModel.openShortcutScanLink()
                intent.action = Intent.ACTION_MAIN
            }
            SecurityStatusWidgetProvider.ACTION_SHORTCUT_AUDIT -> {
                viewModel.openShortcutAudit()
                intent.action = Intent.ACTION_MAIN
            }
        }
    }
}

private data class NavTabSpec(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val NAV_TABS = listOf(
    NavTabSpec(AppTab.Overview, R.string.tab_overview, Icons.Rounded.Radar, Icons.Outlined.Radar),
    NavTabSpec(AppTab.Mechanics, R.string.tab_mechanics, Icons.Rounded.Hub, Icons.Outlined.Hub),
    NavTabSpec(AppTab.Defense, R.string.tab_defense, Icons.Rounded.Shield, Icons.Outlined.Shield),
    NavTabSpec(AppTab.Report, R.string.tab_report, Icons.Rounded.Description, Icons.Outlined.Description),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PegasusReportApp(
    viewModel: ReportViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val showMiniAudioPlayer = uiState.audioState.isPlaying && uiState.selectedTab != AppTab.Overview

    BackHandler(
        enabled = uiState.showReadingSettingsSheet ||
            uiState.selectedVector != null ||
            uiState.selectedTab != AppTab.Overview,
    ) {
        when {
            uiState.showReadingSettingsSheet -> viewModel.setShowReadingSettingsSheet(false)
            uiState.selectedVector != null -> viewModel.dismissVectorDetail()
            uiState.selectedTab != AppTab.Overview -> viewModel.selectTab(AppTab.Overview)
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.setShowReadingSettingsSheet(true) },
                            modifier = Modifier.testTag("top_reading_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FormatSize,
                                contentDescription = "লেখার আকার ও থিম",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        var showShareMenu by remember { mutableStateOf(false) }
                        Box {
                            IconButton(
                                onClick = { showShareMenu = true },
                                modifier = Modifier.testTag("top_share_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = stringResource(R.string.action_share),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            DropdownMenu(
                                expanded = showShareMenu,
                                onDismissRequest = { showShareMenu = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("বাংলা PNG কার্ড শেয়ার") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Image,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        showShareMenu = false
                                        val completed = PegasusReportData.checklistItems.count {
                                            it.id in uiState.checkedChecklistIds
                                        }
                                        SafetyCardExporter.exportAndSharePng(
                                            context = context,
                                            auditSummary = uiState.deviceAudit,
                                            completedChecklistCount = completed,
                                            totalChecklistCount = PegasusReportData.checklistItems.size,
                                        )
                                    },
                                    modifier = Modifier.testTag("share_png_card_item"),
                                )
                                DropdownMenuItem(
                                    text = { Text("সংক্ষিপ্ত টেক্সট শেয়ার") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.TextSnippet,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        showShareMenu = false
                                        sharePlainText(
                                            context = context,
                                            subject = context.getString(R.string.share_report_subject),
                                            body = PegasusReportData.shareSummaryText,
                                        )
                                    },
                                    modifier = Modifier.testTag("share_text_summary_item"),
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
            },
            bottomBar = {
                Column {
                    AnimatedVisibility(
                        visible = showMiniAudioPlayer,
                        enter = slideInVertically { it },
                        exit = slideOutVertically { it },
                    ) {
                        MiniAudioPlayerBar(
                            audioState = uiState.audioState,
                            onOpenOverview = { viewModel.selectTab(AppTab.Overview) },
                            onStop = viewModel::toggleAudioPlayback,
                        )
                    }
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 2.dp,
                        ) {
                            NAV_TABS.forEach { spec ->
                                val selected = uiState.selectedTab == spec.tab
                                val label = stringResource(spec.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(spec.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${spec.tab.route}"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.padding(top = 12.dp))
                        NAV_TABS.forEach { spec ->
                            val selected = uiState.selectedTab == spec.tab
                            val label = stringResource(spec.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(spec.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_rail_${spec.tab.route}"),
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = uiState.selectedTab,
                    animationSpec = tween(durationMillis = 220),
                    label = "tab_crossfade",
                    modifier = Modifier.weight(1f),
                ) { tab ->
                    when (tab) {
                        AppTab.Overview -> OverviewScreen(
                            selectedVector = uiState.selectedVector,
                            audioState = uiState.audioState,
                            onSelectAudioSection = viewModel::selectAudioSection,
                            onToggleAudioPlayback = viewModel::toggleAudioPlayback,
                            onCycleAudioSpeed = viewModel::cycleSpeechRate,
                            onVectorClick = viewModel::openVectorDetail,
                            onDismissVector = viewModel::dismissVectorDetail,
                            onNavigateTab = viewModel::selectTab,
                        )
                        AppTab.Mechanics -> MechanicsScreen(
                            selectedEvolutionIndex = uiState.selectedEvolutionIndex,
                            attackMode = uiState.attackMode,
                            attackStepIndex = uiState.attackStepIndex,
                            isSimulatingAttack = uiState.isSimulatingAttack,
                            isRamCleared = uiState.isRamCleared,
                            onSelectEvolution = viewModel::selectEvolutionStage,
                            onSelectAttackMode = viewModel::setAttackMode,
                            onSelectAttackStep = viewModel::setAttackStep,
                            onNextAttackStep = viewModel::nextAttackStep,
                            onTogglePlayback = viewModel::toggleAttackPlayback,
                            onToggleRamRestart = viewModel::triggerRamRestartDemo,
                        )
                        AppTab.Defense -> DefenseScreen(
                            selectedSubTab = uiState.selectedDefenseSubTab,
                            deviceAudit = uiState.deviceAudit,
                            auditScoreHistory = uiState.auditScoreHistory,
                            isAuditing = uiState.isAuditing,
                            checkedIds = uiState.checkedChecklistIds,
                            linkCheckerInput = uiState.linkCheckerInput,
                            linkRiskReport = uiState.linkRiskReport,
                            linksAnalyzedCount = uiState.linksAnalyzedCount,
                            recentLinkScans = uiState.recentLinkScans,
                            scanHistoryLockEnabled = uiState.scanHistoryLockEnabled,
                            isScanHistoryUnlocked = uiState.isScanHistoryUnlocked,
                            permissionAuditSummary = uiState.permissionAuditSummary,
                            isScanningPermissions = uiState.isScanningPermissions,
                            showSystemAppsInAudit = uiState.showSystemAppsInAudit,
                            restartReminderEnabled = uiState.restartReminderEnabled,
                            restartReminderFrequency = uiState.restartReminderFrequency,
                            reminderFeedbackMessage = uiState.reminderFeedbackMessage,
                            restartTracker = uiState.restartTracker,
                            completedEmergencyIds = uiState.completedEmergencyIds,
                            networkMonitor = uiState.networkMonitor,
                            onSelectSubTab = viewModel::selectDefenseSubTab,
                            onRefreshAudit = viewModel::refreshDeviceAudit,
                            onExportAuditReport = {
                                sharePlainText(
                                    context = context,
                                    subject = "পেগাসাস রিপোর্ট — প্রাথমিক নিরাপত্তা প্রতিবেদন",
                                    body = viewModel.buildExportableAuditReport(),
                                )
                            },
                            onLogRestartToday = viewModel::logRestartToday,
                            onToggleChecklist = viewModel::toggleChecklistItem,
                            onLinkInputChange = viewModel::updateLinkCheckerInput,
                            onAnalyzeLink = viewModel::analyzeLinkInput,
                            onClearLinkChecker = viewModel::clearLinkChecker,
                            onToggleScanHistoryLock = viewModel::setScanHistoryLockEnabled,
                            onUnlockScanHistory = viewModel::unlockScanHistoryForSession,
                            onSelectHistoryScan = viewModel::openHistoryScan,
                            onClearScanHistory = viewModel::clearLinkScanHistory,
                            onRescanPermissions = viewModel::scanInstalledAppPermissions,
                            onToggleShowSystemApps = viewModel::toggleShowSystemAppsInAudit,
                            onSetReminderEnabled = viewModel::setRestartReminderEnabled,
                            onSelectReminderFrequency = viewModel::setRestartReminderFrequency,
                            onSendTestReminder = viewModel::sendTestRestartNotification,
                            onToggleEmergencyStep = viewModel::toggleEmergencyStep,
                            onToggleNetworkMonitor = viewModel::toggleNetworkMonitor,
                            onSelectNetworkScenario = viewModel::setNetworkMonitorScenario,
                            onInjectNetworkAnomaly = viewModel::injectSimulatedNetworkAnomaly,
                            onToggleFilterSuspiciousConnections = viewModel::toggleFilterSuspiciousConnections,
                            onToggleExpandNetworkEvent = viewModel::toggleExpandNetworkEvent,
                            onToggleBlockNetworkEvent = viewModel::toggleBlockNetworkEvent,
                            onInspectNetworkEndpoint = viewModel::inspectNetworkEndpointInLinkChecker,
                            onClearNetworkMonitorLog = viewModel::clearNetworkMonitorLog,
                        )
                        AppTab.Report -> ReportScreen(
                            selectedSubTab = uiState.selectedReportSubTab,
                            selectedCategory = uiState.selectedCaseCategory,
                            showBookmarkedOnly = uiState.showBookmarkedOnly,
                            bookmarkedIds = uiState.bookmarkedCaseIds,
                            glossaryQuery = uiState.glossaryQuery,
                            quizQuestionIndex = uiState.quizQuestionIndex,
                            selectedQuizOptionIndex = uiState.selectedQuizOptionIndex,
                            quizScore = uiState.quizScore,
                            quizCompleted = uiState.quizCompleted,
                            bestQuizScore = uiState.bestQuizScore,
                            phishingScenarioIndex = uiState.phishingScenarioIndex,
                            phishingUserGuessIsPhishing = uiState.phishingUserGuessIsPhishing,
                            phishingScore = uiState.phishingScore,
                            phishingCompleted = uiState.phishingCompleted,
                            bestPhishingScore = uiState.bestPhishingScore,
                            onSelectSubTab = viewModel::selectReportSubTab,
                            onSelectCategory = viewModel::selectCaseCategory,
                            onToggleBookmarkedOnly = viewModel::toggleBookmarkedOnly,
                            onToggleBookmark = viewModel::toggleCaseBookmark,
                            onGlossaryQueryChange = viewModel::updateGlossaryQuery,
                            onSelectQuizOption = viewModel::selectQuizOption,
                            onNextQuizQuestion = viewModel::nextQuizQuestion,
                            onResetQuiz = viewModel::resetQuiz,
                            onSubmitPhishingGuess = viewModel::submitPhishingGuess,
                            onNextPhishingScenario = viewModel::nextPhishingScenario,
                            onResetPhishingChallenge = viewModel::resetPhishingChallenge,
                            onSaveQuizScore = viewModel::recordQuizBestScore,
                        )
                    }
                }
            }
        }
    }

    if (uiState.showReadingSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.setShowReadingSettingsSheet(false) },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            ReadingSettingsSheetContent(
                textScale = uiState.readingTextScale,
                darkThemeEnabled = uiState.darkThemeEnabled,
                scanHistoryLockEnabled = uiState.scanHistoryLockEnabled,
                onTextScaleChange = viewModel::setReadingTextScale,
                onResetTextScale = { viewModel.setReadingTextScale(1.0f) },
                onToggleDarkTheme = viewModel::toggleDarkTheme,
                onToggleScanHistoryLock = viewModel::setScanHistoryLockEnabled,
                onReplayTour = viewModel::replayOnboardingTour,
                onClearAllLocalData = viewModel::clearAllLocalData,
                onClose = { viewModel.setShowReadingSettingsSheet(false) },
            )
        }
    }

    val shouldShowOnboarding =
        uiState.showOnboardingReplay || (uiState.preferencesLoaded && !uiState.hasSeenOnboarding)
    if (shouldShowOnboarding) {
        OnboardingTourDialog(
            onFinish = viewModel::finishOnboarding,
        )
    }
}

private fun sharePlainText(context: Context, subject: String, body: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    runCatching {
        context.startActivity(
            Intent.createChooser(shareIntent, context.getString(R.string.action_share))
        )
    }
}
