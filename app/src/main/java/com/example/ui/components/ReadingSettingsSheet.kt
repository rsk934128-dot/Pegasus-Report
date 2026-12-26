package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.roundToInt

@Composable
fun ReadingSettingsSheetContent(
    textScale: Float,
    darkThemeEnabled: Boolean,
    scanHistoryLockEnabled: Boolean,
    onTextScaleChange: (Float) -> Unit,
    onResetTextScale: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onToggleScanHistoryLock: (Boolean) -> Unit,
    onReplayTour: () -> Unit,
    onClearAllLocalData: () -> Unit,
    onClose: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val percentLabel = "${(textScale * 100).roundToInt().toBengaliDigits()}%"
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.FormatSize,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "পড়ার আরাম ও প্রদর্শন",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            StatusPill(
                text = percentLabel,
                contentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "নমুনা লেখা",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "পেগাসাসের মতো নজরদারি স্পাইওয়্যার থেকে সুরক্ষিত থাকতে নিয়মিত ওএস আপডেট ও ফোন রিস্টার্ট করুন।",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = (15f * textScale).sp,
                        lineHeight = (25f * textScale).sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("ছোট", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("লেখার আকার", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                Text("বড়", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Slider(
                value = textScale,
                onValueChange = onTextScaleChange,
                valueRange = 0.90f..1.25f,
                steps = 6,
                modifier = Modifier.testTag("reading_text_scale_slider"),
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (darkThemeEnabled) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (darkThemeEnabled) "অবসিডিয়ান ডার্ক থিম" else "এডিটোরিয়াল লাইট থিম",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "দীর্ঘক্ষণ পড়ার জন্য চোখের আরামদায়ক কনট্রাস্ট",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Switch(
                checked = darkThemeEnabled,
                onCheckedChange = { onToggleDarkTheme() },
                modifier = Modifier.testTag("reading_sheet_theme_switch"),
            )
        }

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
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = if (scanHistoryLockEnabled) semantic.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "স্ক্যান ইতিহাস লক রাখুন",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "ডিভাইস পিন বা বায়োমেট্রিক ছাড়া দেখা যাবে না",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Switch(
                checked = scanHistoryLockEnabled,
                onCheckedChange = onToggleScanHistoryLock,
                modifier = Modifier.testTag("settings_scan_lock_switch"),
            )
        }

        OutlinedButton(
            onClick = onReplayTour,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("replay_onboarding_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.PlayCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("পরিচিতি ট্যুর আবার দেখুন")
        }

        OutlinedButton(
            onClick = { showClearConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.alert),
            border = BorderStroke(1.dp, semantic.alert.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clear_all_local_data_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("সকল স্থানীয় তথ্য মুছুন")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = onResetTextScale,
                modifier = Modifier
                    .weight(1f)
                    .testTag("reading_reset_button"),
            ) {
                Text("স্বাভাবিক মাপ")
            }
            Button(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .testTag("reading_done_button"),
            ) {
                Text("সম্পন্ন")
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("সব স্থানীয় তথ্য মুছবেন?") },
            text = {
                Text("এতে আপনার স্ক্যান ইতিহাস, বুকমার্ক, রিস্টার্ট স্ট্রিক, রিমাইন্ডার, চেকলিস্ট ও কুইজের স্কোর মুছে যাবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearAllLocalData()
                        onClose()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.alert,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("confirm_clear_all_data_button"),
                ) {
                    Text("হ্যাঁ, মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("বাতিল")
                }
            },
        )
    }
}
