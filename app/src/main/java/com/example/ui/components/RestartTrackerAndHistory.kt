package com.example.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LinkScanHistoryItem
import com.example.data.RestartTrackerState
import com.example.data.RiskLevel
import com.example.ui.theme.LocalSemanticColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun RestartTrackerCard(
    tracker: RestartTrackerState,
    onLogRestartToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val uptimeDays = TimeUnit.MILLISECONDS.toDays(tracker.uptimeMillis)
    val uptimeAccent = when {
        uptimeDays >= 7 -> semantic.alert
        uptimeDays >= 3 -> semantic.warning
        else -> semantic.safe
    }
    val uptimeContainer = when {
        uptimeDays >= 7 -> semantic.alertContainer
        uptimeDays >= 3 -> semantic.warningContainer
        else -> semantic.safeContainer
    }
    val lastLogLabel = if (tracker.lastLoggedEpochMs > 0L) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tracker.lastLoggedEpochMs))
    } else {
        "এখনো নথিভুক্ত হয়নি"
    }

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = uptimeAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "রিস্টার্ট ট্র্যাকার ও উপটাইম",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (tracker.streakCount > 0) {
                    Surface(
                        color = semantic.warningContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = semantic.warning,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "স্ট্রিক: ${tracker.streakCount.toBengaliDigits()}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = semantic.warning,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = uptimeContainer.copy(alpha = 0.6f),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ফোন সচল আছে",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = tracker.uptimeLabel.ifEmpty { "গণনা হচ্ছে…" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = uptimeAccent,
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "সর্বশেষ লগ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = lastLogLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Button(
                onClick = onLogRestartToday,
                enabled = !tracker.loggedToday,
                colors = ButtonDefaults.buttonColors(
                    containerColor = semantic.safe,
                    contentColor = if (semantic.isDark) Color(0xFF042622) else Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_restart_today_button"),
            ) {
                Icon(
                    imageVector = if (tracker.loggedToday) Icons.Rounded.CheckCircle else Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (tracker.loggedToday) "আজকের রিস্টার্ট নথিভুক্ত" else "আজ রিস্টার্ট করেছি")
            }
        }
    }
}

@Composable
fun RecentLinkScansCard(
    history: List<LinkScanHistoryItem>,
    lockEnabled: Boolean,
    isUnlocked: Boolean,
    onToggleLockEnabled: (Boolean) -> Unit,
    onUnlocked: () -> Unit,
    onSelectHistoryItem: (LinkScanHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current

    val unlockLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onUnlocked()
        }
    }

    fun requestDeviceUnlock() {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        @Suppress("DEPRECATION")
        val confirmIntent = if (keyguard?.isDeviceSecure == true) {
            keyguard.createConfirmDeviceCredentialIntent(
                "স্ক্যান ইতিহাস আনলক করুন",
                "সংরক্ষিত লিংক ও মেসেজ ইতিহাস দেখতে আপনার ডিভাইস লক নিশ্চিত করুন।",
            )
        } else {
            null
        }
        if (confirmIntent != null) {
            unlockLauncher.launch(confirmIntent)
        } else {
            // Device has no PIN/password set; unlock gracefully
            onUnlocked()
        }
    }

    val isCurrentlyLocked = lockEnabled && !isUnlocked

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isCurrentlyLocked) semantic.warning.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "সাম্প্রতিক স্ক্যান ইতিহাস",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleLockEnabled(!lockEnabled) },
                        modifier = Modifier.testTag("toggle_scan_history_lock"),
                    ) {
                        Icon(
                            imageVector = if (lockEnabled) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = if (lockEnabled) "লক বন্ধ করুন" else "ইতিহাস লক করুন",
                            tint = if (lockEnabled) semantic.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (history.isNotEmpty() && !isCurrentlyLocked) {
                        IconButton(
                            onClick = onClearHistory,
                            modifier = Modifier.testTag("clear_scan_history_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "ইতিহাস মুছুন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (isCurrentlyLocked) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = semantic.warningContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = semantic.warning,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "স্ক্যান ইতিহাস সুরক্ষিত আছে",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${history.size.toBengaliDigits()}টি সংরক্ষিত স্ক্যান দেখতে ডিভাইস পিন বা বায়োমেট্রিক নিশ্চিত করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilledTonalButton(
                            onClick = { requestDeviceUnlock() },
                            modifier = Modifier.testTag("unlock_scan_history_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আনলক করুন")
                        }
                    }
                }
            } else if (history.isEmpty()) {
                Text(
                    text = "এখনো কোনো লিংক বা বার্তা পরীক্ষা করা হয়নি। যেকোনো অ্যাপ থেকে টেক্সট শেয়ার করে সরাসরি এই টুলে পরীক্ষা করতে পারেন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                history.forEach { item ->
                    val (accent, container) = when (item.riskLevel) {
                        RiskLevel.High -> semantic.alert to semantic.alertContainer
                        RiskLevel.Medium -> semantic.warning to semantic.warningContainer
                        RiskLevel.Low -> semantic.safe to semantic.safeContainer
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectHistoryItem(item) }
                            .testTag("scan_history_item_${item.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.preview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = item.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            StatusPill(
                                text = "${item.riskLevel.label} • ${item.riskScore.toBengaliDigits()}",
                                contentColor = accent,
                                containerColor = container,
                            )
                        }
                    }
                }
            }
        }
    }
}
