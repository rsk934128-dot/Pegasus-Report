package com.example.ui.components

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppPermissionAuditItem
import com.example.data.LinkRiskReport
import com.example.data.PermissionAuditSummary
import com.example.data.ReminderFrequency
import com.example.data.RiskLevel
import com.example.data.SecurityContentData
import com.example.security.RestartReminderScheduler
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinkRiskCheckerCard(
    input: String,
    report: LinkRiskReport?,
    totalScannedCount: Int,
    onInputChange: (String) -> Unit,
    onAnalyze: (String?) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Link,
                        contentDescription = null,
                        tint = semantic.alert,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "লিংক ও মেসেজ ঝুঁকি পরীক্ষক",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                StatusPill(
                    text = "অফলাইন",
                    contentColor = semantic.safe,
                    containerColor = semantic.safeContainer,
                )
            }

            Text(
                text = "সন্দেহজনক এসএমএস বা লিংক পেস্ট করুন। এটি আপনার ফোনেই অফলাইনে ঝুঁকি বিশ্লেষণ করবে—কোনো লিংক খোলা বা সার্ভারে পাঠানো হবে না।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                placeholder = { Text("উদাহরণ: http://wa-check.xyz/otp বা পুরো মেসেজ...") },
                trailingIcon = {
                    if (input.isNotEmpty()) {
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.testTag("link_checker_clear"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "মুছুন",
                            )
                        }
                    }
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("link_checker_input"),
            )

            // Quick example & one-tap clipboard paste-and-scan buttons
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SuggestionChip(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim()
                        if (!clipText.isNullOrEmpty()) {
                            onAnalyze(clipText)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.ContentPaste,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("পেস্ট ও স্ক্যান", maxLines = 1) },
                    modifier = Modifier.testTag("paste_and_scan_chip"),
                )
                SuggestionChip(
                    onClick = { onAnalyze(SecurityContentData.sampleSuspiciousChecks[0]) },
                    label = { Text("নমুনা ফিশিং", maxLines = 1) },
                    modifier = Modifier.testTag("sample_phishing_chip"),
                )
                SuggestionChip(
                    onClick = { onAnalyze(SecurityContentData.sampleSuspiciousChecks[2]) },
                    label = { Text("নিরাপদ বার্তা", maxLines = 1) },
                    modifier = Modifier.testTag("sample_safe_chip"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "মোট পরীক্ষিত: ${totalScannedCount.toBengaliDigits()}টি",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = { onAnalyze(null) },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.testTag("link_checker_analyze_button"),
                ) {
                    Text("ঝুঁকি পরীক্ষা করুন")
                }
            }

            AnimatedVisibility(visible = report != null) {
                if (report != null) {
                    val (accent, container, icon) = when (report.riskLevel) {
                        RiskLevel.High -> Triple(semantic.alert, semantic.alertContainer, Icons.Rounded.ErrorOutline)
                        RiskLevel.Medium -> Triple(semantic.warning, semantic.warningContainer, Icons.Rounded.WarningAmber)
                        RiskLevel.Low -> Triple(semantic.safe, semantic.safeContainer, Icons.Rounded.CheckCircle)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = container.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = report.riskLevel.label,
                                        tint = accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = report.riskLevel.label,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                    )
                                }
                                StatusPill(
                                    text = "স্কোর: ${report.riskScore.toBengaliDigits()}/১০০",
                                    contentColor = accent,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                )
                            }

                            if (report.findings.isNotEmpty()) {
                                report.findings.forEach { finding ->
                                    Column {
                                        Text(
                                            text = "• ${finding.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = finding.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = accent.copy(alpha = 0.25f))
                            Text(
                                text = "পরামর্শ: ${report.recommendation}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RestartReminderCard(
    enabled: Boolean,
    frequency: ReminderFrequency,
    feedbackMessage: String?,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectFrequency: (ReminderFrequency) -> Unit,
    onSendTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    var pendingAction by rememberSaveable { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            when (pendingAction) {
                "enable" -> onToggleEnabled(true)
                "test" -> onSendTest()
            }
        } else {
            onToggleEnabled(false)
        }
        pendingAction = null
    }

    fun requestThenRun(action: String, onAlreadyGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !RestartReminderScheduler.hasNotificationPermission(context)
        ) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onAlreadyGranted()
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (enabled) semantic.safe.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = if (enabled) semantic.safe else semantic.warning,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "রিস্টার্ট রিমাইন্ডার",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "র‍্যাম-ভিত্তিক ঝুঁকি কমাতে নিয়মিত ফোন রিস্টার্টের অনুস্মারক",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = enabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable) {
                            requestThenRun("enable") { onToggleEnabled(true) }
                        } else {
                            onToggleEnabled(false)
                        }
                    },
                    modifier = Modifier.testTag("restart_reminder_switch"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReminderFrequency.entries.forEach { freq ->
                    FilterChip(
                        selected = frequency == freq,
                        onClick = { onSelectFrequency(freq) },
                        label = { Text(freq.label, maxLines = 1) },
                        modifier = Modifier.testTag("reminder_freq_${freq.name.lowercase()}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (enabled) "সক্রিয়: ${frequency.label}" else "বর্তমানে বন্ধ আছে",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (enabled) semantic.safe else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilledTonalButton(
                    onClick = { requestThenRun("test", onSendTest) },
                    modifier = Modifier.testTag("reminder_test_button"),
                ) {
                    Text("পরীক্ষা করুন")
                }
            }

            if (!feedbackMessage.isNullOrBlank()) {
                Text(
                    text = feedbackMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.safe,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PermissionAuditCard(
    summary: PermissionAuditSummary?,
    isScanning: Boolean,
    showSystemApps: Boolean,
    onRescan: () -> Unit,
    onToggleShowSystem: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }

    val displayedApps = summary?.appsWithSensitiveAccess?.filter { showSystemApps || !it.isSystemApp }.orEmpty()
    val previewApps = if (expanded) displayedApps else displayedApps.take(4)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                        imageVector = Icons.Outlined.Security,
                        contentDescription = null,
                        tint = semantic.warning,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "অ্যাপ পারমিশন নিরীক্ষা",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "ক্যামেরা, মাইক্রোফোন ও লোকেশন অনুমতিপ্রাপ্ত অ্যাপ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = onRescan,
                    enabled = !isScanning,
                    modifier = Modifier.testTag("permission_audit_rescan"),
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "পুনরায় স্ক্যান করুন",
                        )
                    }
                }
            }

            if (summary != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MiniAuditCount("ক্যামেরা", summary.cameraCount, semantic.alert, Modifier.weight(1f))
                    MiniAuditCount("মাইক", summary.micCount, semantic.warning, Modifier.weight(1f))
                    MiniAuditCount("লোকেশন", summary.locationCount, semantic.safe, Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${summary.totalScannedApps.toBengaliDigits()}টি অ্যাপ থেকে ${displayedApps.size.toBengaliDigits()}টি শনাক্ত",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilterChip(
                        selected = showSystemApps,
                        onClick = onToggleShowSystem,
                        label = { Text("সিস্টেম অ্যাপ", maxLines = 1) },
                        modifier = Modifier.testTag("toggle_system_apps_chip"),
                    )
                }

                if (previewApps.isEmpty()) {
                    Text(
                        text = "এই ফিল্টারে সংবেদনশীল পারমিশনপ্রাপ্ত কোনো অ্যাপ পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.safe,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        previewApps.forEach { app ->
                            AppPermissionRow(
                                app = app,
                                onOpenDetails = {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.fromParts("package", app.packageName, null)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                            )
                        }
                    }

                    if (displayedApps.size > 4) {
                        TextButton(
                            onClick = { expanded = !expanded },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("permission_audit_expand_button"),
                        ) {
                            Text(
                                if (expanded) "কম দেখুন" else "আরও ${(displayedApps.size - 4).toBengaliDigits()}টি অ্যাপ দেখুন"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniAuditCount(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toBengaliDigits(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppPermissionRow(
    app: AppPermissionAuditItem,
    onOpenDetails: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val riskColor = when (app.riskLevel) {
        RiskLevel.High -> semantic.alert
        RiskLevel.Medium -> semantic.warning
        RiskLevel.Low -> semantic.safe
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetails)
            .testTag("perm_app_${app.packageName}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "পারমিশন সেটিংস খুলুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                app.grantedPermissions.forEach { perm ->
                    StatusPill(
                        text = perm.label,
                        contentColor = riskColor,
                        containerColor = MaterialTheme.colorScheme.surface,
                    )
                }
            }
        }
    }
}

@Composable
fun EmergencyProtocolCard(
    completedIds: Set<String>,
    onToggleStep: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val steps = SecurityContentData.emergencySteps
    val doneCount = steps.count { it.id in completedIds }
    val progress = if (steps.isNotEmpty()) doneCount.toFloat() / steps.size else 0f
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.alert.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .testTag("emergency_protocol_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = semantic.alert,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "জরুরি সাড়া প্রোটোকল",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "ফোন সংক্রমিত মনে হলে করণীয় (${doneCount.toBengaliDigits()}/${steps.size.toBengaliDigits()})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                color = semantic.alert,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEach { step ->
                        val checked = step.id in completedIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleStep(step.id) }
                                .testTag("emergency_step_${step.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (checked) semantic.safeContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (checked) semantic.safe.copy(alpha = 0.45f) else Color.Transparent,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleStep(step.id) },
                                    colors = CheckboxDefaults.colors(checkedColor = semantic.safe),
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = step.phaseLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (checked) semantic.safe else semantic.alert,
                                    )
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = step.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "টিপস: ${step.tip}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
