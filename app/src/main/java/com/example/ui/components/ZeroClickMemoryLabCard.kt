package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MemoryCellKind
import com.example.data.MemoryCorruptionType
import com.example.data.MemoryExploitLabData
import com.example.data.MemorySlotVisual
import com.example.ui.theme.LocalSemanticColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZeroClickMemoryLabCard(
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    var selectedTypeName by rememberSaveable { mutableStateOf(MemoryCorruptionType.BufferOverflow.name) }
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var mitigationEnabled by rememberSaveable { mutableStateOf(false) }
    var isAutoPlaying by remember { mutableStateOf(false) }

    val selectedType = remember(selectedTypeName) {
        MemoryCorruptionType.entries.firstOrNull { it.name == selectedTypeName }
            ?: MemoryCorruptionType.BufferOverflow
    }
    val steps = remember(selectedType) { MemoryExploitLabData.stepsFor(selectedType) }
    val safeStepIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeStepIndex]
    val slots = remember(selectedType, safeStepIndex, mitigationEnabled) {
        MemoryExploitLabData.buildSlotsForStep(selectedType, safeStepIndex, mitigationEnabled)
    }

    LaunchedEffect(isAutoPlaying, selectedType, mitigationEnabled) {
        if (isAutoPlaying) {
            if (stepIndex >= steps.lastIndex) {
                stepIndex = 0
            }
            while (stepIndex < steps.lastIndex) {
                delay(1800L)
                stepIndex = (stepIndex + 1).coerceAtMost(steps.lastIndex)
            }
            delay(500L)
            isAutoPlaying = false
        }
    }

    val isHijackedNow = currentStep.isRedirected && !mitigationEnabled
    val isBlockedNow = currentStep.isBlockedWhenDefended && mitigationEnabled
    val activeAccent = when {
        isHijackedNow -> semantic.alert
        isBlockedNow -> semantic.safe
        safeStepIndex in 1..2 -> semantic.warning
        else -> semantic.safe
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("zero_click_memory_lab_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isHijackedNow) {
                semantic.alert.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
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
                        imageVector = Icons.Outlined.Memory,
                        contentDescription = null,
                        tint = activeAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "মেমোরি দুর্নীতি ল্যাব (জিরো-ক্লিক)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "ক্লিক ছাড়াই কীভাবে RAM-এ ত্রুটি ঘটে ও তা আটকানো যায়",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StatusPill(
                    text = "শিক্ষামূলক",
                    contentColor = semantic.warning,
                    containerColor = semantic.warningContainer,
                )
            }

            // Safety Simulation Disclaimer
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = semantic.warningContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Science,
                        contentDescription = "শিক্ষামূলক মডেল",
                        tint = semantic.warning,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "এটি সম্পূর্ণ ধারণাগত ও শিক্ষামূলক দৃষ্টান্ত—আপনার ফোনের প্রকৃত মেমোরি পড়া বা কোনো কোড চালানো হয় না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Mechanism Selector
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                MemoryCorruptionType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = selectedType == type,
                        onClick = {
                            isAutoPlaying = false
                            selectedTypeName = type.name
                            stepIndex = 0
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = MemoryCorruptionType.entries.size,
                        ),
                        modifier = Modifier.testTag("memory_type_${type.name.lowercase()}"),
                    ) {
                        Text(type.label, maxLines = 1)
                    }
                }
            }

            // Modern OS Defense Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (mitigationEnabled) {
                    semantic.safeContainer.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                border = BorderStroke(
                    1.dp,
                    if (mitigationEnabled) semantic.safe.copy(alpha = 0.45f) else Color.Transparent,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = if (mitigationEnabled) semantic.safe else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "আধুনিক ওএস সুরক্ষা (Bounds / Canary / ASLR)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (mitigationEnabled) "সুরক্ষা চালু: সীমা লঙ্ঘন হলে প্রতিরোধ দেখুন" else "সুরক্ষা বন্ধ: দুর্বল পার্সারে ঝুঁকি দেখুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = mitigationEnabled,
                        onCheckedChange = {
                            isAutoPlaying = false
                            mitigationEnabled = it
                        },
                        modifier = Modifier.testTag("memory_mitigation_switch"),
                    )
                }
            }

            // Visual Memory Map Container
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (semantic.isDark) Color(0xFF0A0F19) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (selectedType == MemoryCorruptionType.BufferOverflow) {
                                "RAM স্ট্যাক লেআউট (ধারণাগত)"
                            } else {
                                "RAM হিপ লেআউট (ধারণাগত)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        StatusPill(
                            text = when {
                                isHijackedNow -> "নিয়ন্ত্রণ পরিবর্তিত!"
                                isBlockedNow -> "সুরক্ষায় প্রতিরোধিত"
                                else -> "ধাপ ${currentStep.stepNumber.toBengaliDigits()}/৫"
                            },
                            contentColor = activeAccent,
                            containerColor = activeAccent.copy(alpha = 0.16f),
                        )
                    }

                    // 6-cell interactive memory grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        slots.forEach { slot ->
                            MemoryCellBox(
                                slot = slot,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Control-flow Canvas visualization
                    MemoryControlFlowCanvas(
                        isHijacked = isHijackedNow,
                        isBlocked = isBlockedNow,
                        safeColor = semantic.safe,
                        alertColor = semantic.alert,
                        warningColor = semantic.warning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    )

                    // Compact Color Legend
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LegendDot(label = "নিরাপদ", color = semantic.safe)
                        LegendDot(label = "নীরব ডেটা", color = semantic.warning)
                        LegendDot(label = "অতিক্রম/ঝুঁকি", color = semantic.alert)
                    }
                }
            }

            // Step selector pills (1..5)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                steps.forEachIndexed { idx, step ->
                    val active = idx == safeStepIndex
                    FilterChip(
                        selected = active,
                        onClick = {
                            isAutoPlaying = false
                            stepIndex = idx
                        },
                        label = {
                            Text(
                                text = step.stepNumber.toBengaliDigits(),
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("memory_step_chip_${idx + 1}"),
                    )
                }
            }

            // Step Explanation Card
            AnimatedContent(
                targetState = Triple(currentStep, mitigationEnabled, selectedType),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "memory_step_explanation",
            ) { (step, defended, _) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusPill(
                            text = if (defended && step.isBlockedWhenDefended) {
                                "${step.badge} • প্রতিরোধিত"
                            } else {
                                step.badge
                            },
                            contentColor = activeAccent,
                            containerColor = activeAccent.copy(alpha = 0.14f),
                        )
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (defended) step.defendedDescription else step.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = step.technicalNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Playback & Step Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        isAutoPlaying = false
                        stepIndex = (safeStepIndex - 1).coerceAtLeast(0)
                    },
                    enabled = safeStepIndex > 0,
                    modifier = Modifier.testTag("memory_lab_prev_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "আগের ধাপ",
                    )
                }

                FilledTonalButton(
                    onClick = { isAutoPlaying = !isAutoPlaying },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("memory_lab_play_button"),
                ) {
                    Icon(
                        imageVector = if (isAutoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isAutoPlaying) "থামান" else "স্বয়ংক্রিয়", maxLines = 1)
                }

                Button(
                    onClick = {
                        isAutoPlaying = false
                        stepIndex = if (safeStepIndex >= steps.lastIndex) 0 else safeStepIndex + 1
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeAccent,
                        contentColor = if (semantic.isDark && activeAccent == semantic.safe) {
                            Color(0xFF042622)
                        } else {
                            Color.White
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("memory_lab_next_button"),
                ) {
                    Text(if (safeStepIndex >= steps.lastIndex) "পুনরায়" else "পরবর্তী ধাপ", maxLines = 1)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (safeStepIndex >= steps.lastIndex) {
                            Icons.Rounded.Refresh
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

@Composable
private fun MemoryCellBox(
    slot: MemorySlotVisual,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val targetBg = when (slot.kind) {
        MemoryCellKind.Empty -> MaterialTheme.colorScheme.surface
        MemoryCellKind.SafeData -> semantic.safeContainer.copy(alpha = 0.72f)
        MemoryCellKind.IncomingPayload -> semantic.warningContainer.copy(alpha = 0.85f)
        MemoryCellKind.OverflowByte -> semantic.alertContainer.copy(alpha = 0.90f)
        MemoryCellKind.FreedSlot -> MaterialTheme.colorScheme.surfaceContainerHigh
        MemoryCellKind.GuardCanary -> semantic.safe.copy(alpha = 0.22f)
        MemoryCellKind.ControlPointerSafe -> semantic.safeContainer.copy(alpha = 0.9f)
        MemoryCellKind.ControlPointerHijacked -> semantic.alert.copy(alpha = 0.35f)
        MemoryCellKind.BlockedShield -> semantic.safe.copy(alpha = 0.32f)
    }
    val targetBorder = when (slot.kind) {
        MemoryCellKind.Empty -> MaterialTheme.colorScheme.outlineVariant
        MemoryCellKind.SafeData,
        MemoryCellKind.GuardCanary,
        MemoryCellKind.ControlPointerSafe,
        MemoryCellKind.BlockedShield -> semantic.safe
        MemoryCellKind.IncomingPayload -> semantic.warning
        MemoryCellKind.OverflowByte,
        MemoryCellKind.ControlPointerHijacked -> semantic.alert
        MemoryCellKind.FreedSlot -> MaterialTheme.colorScheme.outline
    }

    val animatedBg by animateColorAsState(targetValue = targetBg, label = "cell_bg")
    val animatedBorder by animateColorAsState(targetValue = targetBorder, label = "cell_border")

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = animatedBg,
        border = BorderStroke(1.2.dp, animatedBorder),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = slot.addressLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = slot.shortValue,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
                color = animatedBorder,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                text = slot.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MemoryControlFlowCanvas(
    isHijacked: Boolean,
    isBlocked: Boolean,
    safeColor: Color,
    alertColor: Color,
    warningColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val startX = w * 0.14f
        val endX = w * 0.86f
        val midY = h * 0.56f
        val lineColor = when {
            isHijacked -> alertColor
            isBlocked -> safeColor
            else -> safeColor.copy(alpha = 0.78f)
        }

        // Control source & target nodes
        drawCircle(
            color = warningColor.copy(alpha = 0.25f),
            radius = 8.dp.toPx(),
            center = Offset(startX, midY),
        )
        drawCircle(
            color = warningColor,
            radius = 4.dp.toPx(),
            center = Offset(startX, midY),
        )

        val curvePath = Path().apply {
            moveTo(startX + 10.dp.toPx(), midY)
            if (isHijacked) {
                // Sharp upward detour representing redirected control flow
                quadraticTo(w * 0.50f, h * 0.04f, endX - 10.dp.toPx(), h * 0.30f)
            } else {
                quadraticTo(w * 0.50f, h * 0.74f, endX - 10.dp.toPx(), midY)
            }
        }

        drawPath(
            path = curvePath,
            color = lineColor,
            style = Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = if (isBlocked) {
                    PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                } else {
                    null
                },
            ),
        )

        if (isBlocked) {
            // Vertical shield bar blocking overflow mid-way
            val barrierX = w * 0.62f
            drawRoundRect(
                color = safeColor,
                topLeft = Offset(barrierX - 3.dp.toPx(), h * 0.18f),
                size = Size(6.dp.toPx(), h * 0.64f),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            )
        }

        val targetCenter = if (isHijacked) Offset(endX, h * 0.30f) else Offset(endX, midY)
        drawCircle(
            color = lineColor.copy(alpha = 0.26f),
            radius = 8.dp.toPx(),
            center = targetCenter,
        )
        drawCircle(
            color = lineColor,
            radius = 4.dp.toPx(),
            center = targetCenter,
        )
    }
}

@Composable
private fun LegendDot(
    label: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
