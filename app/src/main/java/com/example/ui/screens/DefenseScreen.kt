package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AuditScorePoint
import com.example.data.CheckStatus
import com.example.data.ChecklistItem
import com.example.data.DefenseSubTab
import com.example.data.DeviceAuditSummary
import com.example.data.DeviceSecurityCheck
import com.example.data.LinkRiskReport
import com.example.data.LinkScanHistoryItem
import com.example.data.NetworkConnectionEvent
import com.example.data.NetworkMonitorScenario
import com.example.data.NetworkMonitorState
import com.example.data.PegasusReportData
import com.example.data.PermissionAuditSummary
import com.example.data.ReminderFrequency
import com.example.data.RestartTrackerState
import com.example.data.SettingsShortcut
import com.example.ui.components.EmergencyHelpDirectoryCard
import com.example.ui.components.EmergencyProtocolCard
import com.example.ui.components.LinkRiskCheckerCard
import com.example.ui.components.NetworkMonitorCard
import com.example.ui.components.PermissionAuditCard
import com.example.ui.components.RecentLinkScansCard
import com.example.ui.components.RestartReminderCard
import com.example.ui.components.RestartTrackerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SecurityScoreGauge
import com.example.ui.components.SecurityScoreTrendCard
import com.example.ui.components.StatusPill
import com.example.ui.components.UrlAnatomyLabCard
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.LocalSemanticColors

@Composable
fun DefenseScreen(
    selectedSubTab: DefenseSubTab,
    deviceAudit: DeviceAuditSummary?,
    auditScoreHistory: List<AuditScorePoint>,
    isAuditing: Boolean,
    checkedIds: Set<String>,
    linkCheckerInput: String,
    linkRiskReport: LinkRiskReport?,
    linksAnalyzedCount: Int,
    recentLinkScans: List<LinkScanHistoryItem>,
    scanHistoryLockEnabled: Boolean,
    isScanHistoryUnlocked: Boolean,
    permissionAuditSummary: PermissionAuditSummary?,
    isScanningPermissions: Boolean,
    showSystemAppsInAudit: Boolean,
    restartReminderEnabled: Boolean,
    restartReminderFrequency: ReminderFrequency,
    reminderFeedbackMessage: String?,
    restartTracker: RestartTrackerState,
    completedEmergencyIds: Set<String>,
    networkMonitor: NetworkMonitorState,
    onSelectSubTab: (DefenseSubTab) -> Unit,
    onRefreshAudit: () -> Unit,
    onExportAuditReport: () -> Unit,
    onLogRestartToday: () -> Unit,
    onToggleChecklist: (String) -> Unit,
    onLinkInputChange: (String) -> Unit,
    onAnalyzeLink: (String?) -> Unit,
    onClearLinkChecker: () -> Unit,
    onToggleScanHistoryLock: (Boolean) -> Unit,
    onUnlockScanHistory: () -> Unit,
    onSelectHistoryScan: (LinkScanHistoryItem) -> Unit,
    onClearScanHistory: () -> Unit,
    onRescanPermissions: () -> Unit,
    onToggleShowSystemApps: () -> Unit,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSelectReminderFrequency: (ReminderFrequency) -> Unit,
    onSendTestReminder: () -> Unit,
    onToggleEmergencyStep: (String) -> Unit,
    onToggleNetworkMonitor: () -> Unit,
    onSelectNetworkScenario: (NetworkMonitorScenario) -> Unit,
    onInjectNetworkAnomaly: () -> Unit,
    onToggleFilterSuspiciousConnections: () -> Unit,
    onToggleExpandNetworkEvent: (String) -> Unit,
    onToggleBlockNetworkEvent: (String) -> Unit,
    onInspectNetworkEndpoint: (NetworkConnectionEvent) -> Unit,
    onClearNetworkMonitorLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    val totalChecklist = PegasusReportData.checklistItems.size
    val completedCount = PegasusReportData.checklistItems.count { it.id in checkedIds }
    val checklistProgress = if (totalChecklist > 0) completedCount.toFloat() / totalChecklist else 0f

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Compact Sub-Tab Switcher
            item(key = "defense_subtabs") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    DefenseSubTab.entries.forEachIndexed { index, subTab ->
                        SegmentedButton(
                            selected = selectedSubTab == subTab,
                            onClick = { onSelectSubTab(subTab) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = DefenseSubTab.entries.size,
                            ),
                            modifier = Modifier.testTag("defense_subtab_${subTab.name.lowercase()}"),
                        ) {
                            Text(text = subTab.label, maxLines = 1)
                        }
                    }
                }
            }

            when (selectedSubTab) {
                DefenseSubTab.Audit -> {
                    item(key = "audit_header") {
                        SectionHeader(
                            eyebrow = "লাইভ ডিভাইস যাচাই",
                            title = "আপনার ফোনের প্রাথমিক নিরাপত্তা",
                            accentColor = semantic.safe,
                            trailing = {
                                FilledTonalButton(
                                    onClick = onRefreshAudit,
                                    enabled = !isAuditing,
                                    modifier = Modifier.testTag("refresh_audit_button"),
                                ) {
                                    if (isAuditing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = stringResource(R.string.action_refresh_audit),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("যাচাই")
                                }
                            },
                        )
                    }

                    if (deviceAudit != null) {
                        item(key = "score_card") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    ) {
                                        SecurityScoreGauge(scorePercent = deviceAudit.scorePercent)
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "${deviceAudit.safeCount.toBengaliDigits()}/${deviceAudit.totalCount.toBengaliDigits()}টি সূচক নিরাপদ",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = "ডিভাইসের প্রকৃত সিস্টেম সেটিংস থেকে পঠিত প্রাথমিক মূল্যায়ন। কোনো ব্যক্তিগত তথ্য বাইরে যায় না।",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = "সর্বশেষ যাচাই: ${deviceAudit.auditedTimestampLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = semantic.safe,
                                            )
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = onExportAuditReport,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("export_audit_report_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("রিপোর্ট এক্সপোর্ট / শেয়ার করুন")
                                    }
                                }
                            }
                        }

                        item(key = "score_trend_card") {
                            SecurityScoreTrendCard(history = auditScoreHistory)
                        }

                        item(key = "restart_tracker_card") {
                            RestartTrackerCard(
                                tracker = restartTracker,
                                onLogRestartToday = onLogRestartToday,
                            )
                        }

                        items(items = deviceAudit.checks, key = { it.id }) { check ->
                            DeviceCheckRow(
                                check = check,
                                onOpenSetting = { shortcut -> openAndroidSettings(context, shortcut) },
                            )
                        }

                        item(key = "audit_disclaimer") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "দ্রষ্টব্য: পেগাসাস শনাক্ত করতে বিশেষায়িত ফরেনসিক বিশ্লেষণের প্রয়োজন হয়। এই তালিকাটি শুধু অ্যান্ড্রয়েডের উন্মুক্ত নিরাপত্তা সেটিংস যাচাই করে।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                DefenseSubTab.Tools -> {
                    item(key = "active_tools_header") {
                        SectionHeader(
                            eyebrow = "সক্রিয় সুরক্ষা টুলস",
                            title = "লিংক পরীক্ষা, শিক্ষামূলক ল্যাব ও পারমিশন",
                            accentColor = semantic.alert,
                        )
                    }

                    item(key = "link_checker_tool") {
                        LinkRiskCheckerCard(
                            input = linkCheckerInput,
                            report = linkRiskReport,
                            totalScannedCount = linksAnalyzedCount,
                            onInputChange = onLinkInputChange,
                            onAnalyze = onAnalyzeLink,
                            onClear = onClearLinkChecker,
                        )
                    }

                    item(key = "url_anatomy_lab_tool") {
                        UrlAnatomyLabCard(
                            onTryExampleInChecker = { sampleUrl ->
                                onAnalyzeLink(sampleUrl)
                            },
                        )
                    }

                    item(key = "recent_scans_tool") {
                        RecentLinkScansCard(
                            history = recentLinkScans,
                            lockEnabled = scanHistoryLockEnabled,
                            isUnlocked = isScanHistoryUnlocked,
                            onToggleLockEnabled = onToggleScanHistoryLock,
                            onUnlocked = onUnlockScanHistory,
                            onSelectHistoryItem = onSelectHistoryScan,
                            onClearHistory = onClearScanHistory,
                        )
                    }

                    item(key = "network_monitor_tool") {
                        NetworkMonitorCard(
                            state = networkMonitor,
                            onToggleRunning = onToggleNetworkMonitor,
                            onSelectScenario = onSelectNetworkScenario,
                            onInjectAnomaly = onInjectNetworkAnomaly,
                            onToggleFilterSuspicious = onToggleFilterSuspiciousConnections,
                            onToggleExpandEvent = onToggleExpandNetworkEvent,
                            onToggleBlockEvent = onToggleBlockNetworkEvent,
                            onInspectEndpoint = onInspectNetworkEndpoint,
                            onClearLog = onClearNetworkMonitorLog,
                        )
                    }

                    item(key = "restart_reminder_tool") {
                        RestartReminderCard(
                            enabled = restartReminderEnabled,
                            frequency = restartReminderFrequency,
                            feedbackMessage = reminderFeedbackMessage,
                            onToggleEnabled = onSetReminderEnabled,
                            onSelectFrequency = onSelectReminderFrequency,
                            onSendTest = onSendTestReminder,
                        )
                    }

                    item(key = "permission_audit_tool") {
                        PermissionAuditCard(
                            summary = permissionAuditSummary,
                            isScanning = isScanningPermissions,
                            showSystemApps = showSystemAppsInAudit,
                            onRescan = onRescanPermissions,
                            onToggleShowSystem = onToggleShowSystemApps,
                        )
                    }
                }

                DefenseSubTab.Checklist -> {
                    item(key = "emergency_header") {
                        SectionHeader(
                            eyebrow = "তাৎক্ষণিক পদক্ষেপ",
                            title = "জরুরি সাড়া ও নিরাপত্তা চেকলিস্ট",
                            accentColor = semantic.safe,
                        )
                    }

                    item(key = "emergency_protocol_tool") {
                        EmergencyProtocolCard(
                            completedIds = completedEmergencyIds,
                            onToggleStep = onToggleEmergencyStep,
                        )
                    }

                    item(key = "emergency_help_directory") {
                        EmergencyHelpDirectoryCard()
                    }

                    item(key = "checklist_progress") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "সম্পন্ন অভ্যাস: ${completedCount.toBengaliDigits()} / ${totalChecklist.toBengaliDigits()}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    StatusPill(
                                        text = "${(checklistProgress * 100).toInt().toBengaliDigits()}%",
                                        contentColor = semantic.safe,
                                        containerColor = semantic.safeContainer,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { checklistProgress },
                                    color = semantic.safe,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                            }
                        }
                    }

                    items(items = PegasusReportData.checklistItems, key = { it.id }) { item ->
                        ChecklistRowCard(
                            item = item,
                            checked = item.id in checkedIds,
                            onToggle = { onToggleChecklist(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceCheckRow(
    check: DeviceSecurityCheck,
    onOpenSetting: (SettingsShortcut) -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val (color, container, label, icon) = when (check.status) {
        CheckStatus.Safe -> Quad(semantic.safe, semantic.safeContainer, "সুরক্ষিত", Icons.Rounded.CheckCircle)
        CheckStatus.Warning -> Quad(semantic.warning, semantic.warningContainer, "সতর্কতা", Icons.Rounded.WarningAmber)
        CheckStatus.NeedsAttention -> Quad(semantic.alert, semantic.alertContainer, "পদক্ষেপ নিন", Icons.Rounded.ErrorOutline)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = color,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = check.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = check.detectedValue,
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                        )
                    }
                }
                StatusPill(
                    text = label,
                    contentColor = color,
                    containerColor = container,
                )
            }
            Text(
                text = check.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (check.shortcut != null && check.actionLabel != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = { onOpenSetting(check.shortcut) },
                        modifier = Modifier.testTag("open_setting_${check.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(check.actionLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistRowCard(
    item: ChecklistItem,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val borderColor by animateColorAsState(
        targetValue = if (checked) semantic.safe.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
        label = "checklist_border",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("checklist_item_${item.id}")
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        color = if (checked) semantic.safeContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = semantic.safe,
                ),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(
                        text = "কেন জরুরি: ${item.reasonFromReport}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun openAndroidSettings(context: Context, shortcut: SettingsShortcut) {
    val primaryAction = when (shortcut) {
        SettingsShortcut.Security -> Settings.ACTION_SECURITY_SETTINGS
        SettingsShortcut.SystemUpdate -> "android.settings.SYSTEM_UPDATE_SETTINGS"
        SettingsShortcut.DeveloperOptions -> Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        SettingsShortcut.Privacy -> Settings.ACTION_PRIVACY_SETTINGS
    }
    val launched = runCatching {
        context.startActivity(Intent(primaryAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess
    if (!launched) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
