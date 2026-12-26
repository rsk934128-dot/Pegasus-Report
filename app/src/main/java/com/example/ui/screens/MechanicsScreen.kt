package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttackMode
import com.example.data.PegasusReportData
import com.example.ui.components.AttackFlowVisualizer
import com.example.ui.components.ReportDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.ZeroClickMemoryLabCard
import com.example.ui.theme.LocalSemanticColors

@Composable
fun MechanicsScreen(
    selectedEvolutionIndex: Int,
    attackMode: AttackMode,
    attackStepIndex: Int,
    isSimulatingAttack: Boolean,
    isRamCleared: Boolean,
    onSelectEvolution: (Int) -> Unit,
    onSelectAttackMode: (AttackMode) -> Unit,
    onSelectAttackStep: (Int) -> Unit,
    onNextAttackStep: () -> Unit,
    onTogglePlayback: () -> Unit,
    onToggleRamRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val activeSteps = if (attackMode == AttackMode.ZeroClick) {
        PegasusReportData.zeroClickSteps
    } else {
        PegasusReportData.spearPhishingSteps
    }
    val safeStepIndex = attackStepIndex.coerceIn(0, activeSteps.lastIndex)
    val currentStep = activeSteps[safeStepIndex]
    val modeAccent = if (attackMode == AttackMode.ZeroClick) semantic.alert else semantic.warning

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Interactive Attack Visualizer
            item(key = "visualizer_header") {
                SectionHeader(
                    eyebrow = "আক্রমণের কৌশল",
                    title = "কীভাবে ডিভাইসে প্রবেশ করে",
                    accentColor = semantic.alert,
                )
            }

            item(key = "attack_visualizer_card") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = attackMode == AttackMode.ZeroClick,
                                onClick = { onSelectAttackMode(AttackMode.ZeroClick) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("mode_zero_click"),
                            ) {
                                Text("জিরো-ক্লিক", maxLines = 1)
                            }
                            SegmentedButton(
                                selected = attackMode == AttackMode.SpearPhishing,
                                onClick = { onSelectAttackMode(AttackMode.SpearPhishing) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("mode_spear_phishing"),
                            ) {
                                Text("স্পিয়ার ফিশিং", maxLines = 1)
                            }
                        }

                        ReportDrawableImage(
                            drawableRes = R.drawable.img_zero_click,
                            contentDescription = stringResource(R.string.cd_zero_click_art),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 8.5f)
                                .clip(RoundedCornerShape(14.dp)),
                        )

                        AttackFlowVisualizer(
                            steps = activeSteps,
                            activeStepIndex = safeStepIndex,
                            accentColor = modeAccent,
                            onStepSelected = onSelectAttackStep,
                        )

                        AnimatedContent(
                            targetState = currentStep,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "attack_step_detail",
                        ) { step ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, modeAccent.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    StatusPill(
                                        text = step.badge,
                                        contentColor = modeAccent,
                                        containerColor = modeAccent.copy(alpha = 0.14f),
                                    )
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = step.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = onTogglePlayback,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("attack_play_pause_button"),
                            ) {
                                Icon(
                                    imageVector = if (isSimulatingAttack) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSimulatingAttack) "থামান" else "স্বয়ংক্রিয় দেখুন")
                            }
                            Button(
                                onClick = onNextAttackStep,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = modeAccent,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("attack_next_step_button"),
                            ) {
                                Text(
                                    if (safeStepIndex >= activeSteps.lastIndex) "পুনরায় শুরু" else "পরবর্তী ধাপ"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = if (safeStepIndex >= activeSteps.lastIndex) {
                                        Icons.Outlined.Refresh
                                    } else {
                                        Icons.AutoMirrored.Filled.ArrowForward
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Zero-Click Memory Corruption Visualization Lab
            item(key = "memory_corruption_lab") {
                ZeroClickMemoryLabCard()
            }

            // Evolution Timeline
            item(key = "timeline_header") {
                SectionHeader(
                    eyebrow = "আক্রমণের বিবর্তন",
                    title = "২০১৬ থেকে আধুনিক জিরো-ক্লিক",
                    accentColor = semantic.warning,
                )
            }

            item(key = "timeline_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PegasusReportData.evolutionStages.forEachIndexed { index, stage ->
                        val isSelected = index == selectedEvolutionIndex
                        val badgeColor = if (stage.userActionRequired) semantic.warning else semantic.alert
                        val badgeContainer = if (stage.userActionRequired) semantic.warningContainer else semantic.alertContainer

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("evolution_stage_$index")
                                .clickable { onSelectEvolution(index) },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.surfaceContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) badgeColor else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stage.yearLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = badgeColor,
                                    )
                                    StatusPill(
                                        text = stage.mechanismTag,
                                        contentColor = badgeColor,
                                        containerColor = badgeContainer,
                                    )
                                }
                                Text(
                                    text = stage.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stage.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (isSelected) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text(
                                            text = "উদাহরণ: ${stage.keyExample}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Amnesty International Findings & RAM Stealth Simulator
            item(key = "stealth_header") {
                SectionHeader(
                    eyebrow = "প্রবেশাধিকার ও গোপনীয়তা",
                    title = "র‍্যাম অবস্থান ও ছদ্মবেশী ট্রাফিক",
                    accentColor = semantic.safe,
                )
            }

            item(key = "ram_card") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column {
                        ReportDrawableImage(
                            drawableRes = R.drawable.img_ram_stealth,
                            contentDescription = stringResource(R.string.cd_ram_stealth_art),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "অস্থায়ী মেমোরি (RAM) বনাম স্থায়ী স্টোরেজ",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "অ্যামনেস্টি ইন্টারন্যাশনালের গবেষণা অনুযায়ী, নতুন সংস্করণগুলো স্থায়ী ফাইলের বদলে মূলত র‍্যামে থাকে। তাই ফোন রিস্টার্ট করলে অস্থায়ী মেমোরিতে থাকা অনেক চিহ্ন মুছে যায়।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            // Interactive Restart Demonstration
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isRamCleared) semantic.safeContainer else semantic.alertContainer,
                                border = BorderStroke(
                                    1.dp,
                                    (if (isRamCleared) semantic.safe else semantic.alert).copy(alpha = 0.4f),
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isRamCleared) Icons.Rounded.CheckCircle else Icons.Outlined.Memory,
                                        contentDescription = null,
                                        tint = if (isRamCleared) semantic.safe else semantic.alert,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isRamCleared) "রিস্টার্টের পর: অস্থায়ী র‍্যাম পরিষ্কার" else "সচল অবস্থা: র‍্যামে অস্থায়ী চিহ্ন সক্রিয়",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = if (isRamCleared) {
                                                "অনেক র‍্যাম-ভিত্তিক প্রসেস মুছে গেছে; তবে নতুন জিরো-ক্লিক আক্রমণ ঠেকাতে আপডেট জরুরি।"
                                            } else {
                                                "স্থায়ী ফাইল না থাকায় সাধারণ স্ক্যানারে শনাক্ত করা কঠিন হয়।"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onToggleRamRestart,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRamCleared) MaterialTheme.colorScheme.surfaceContainerHigh else semantic.safe,
                                    contentColor = if (isRamCleared) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else if (semantic.isDark) {
                                        Color(0xFF042622)
                                    } else {
                                        Color.White
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ram_restart_demo_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (isRamCleared) "সচল অবস্থা আবার দেখুন" else "রিস্টার্ট প্রভাব দেখুন"
                                )
                            }
                        }
                    }
                }
            }

            // Root & Disguised Traffic Info Row
            item(key = "amnesty_highlights") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = semantic.alert,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "রুট ক্ষমতা",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "ডিভাইসের সর্বোচ্চ প্রশাসনিক নিয়ন্ত্রণ নিয়ে নিরাপত্তা সীমা অতিক্রম করতে পারে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NetworkCheck,
                                contentDescription = null,
                                tint = semantic.warning,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "ছদ্মবেশী ট্রাফিক",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "অ্যাপল ফটোস বা মিউজিকের মতো সাধারণ অ্যাপের নেটওয়ার্ক ট্রাফিক ব্যবহার করে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
