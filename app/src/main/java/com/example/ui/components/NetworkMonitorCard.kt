package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NetworkConnectionEvent
import com.example.data.NetworkConnectionStatus
import com.example.data.NetworkMonitorScenario
import com.example.data.NetworkMonitorState
import com.example.data.TrafficSamplePoint
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NetworkMonitorCard(
    state: NetworkMonitorState,
    onToggleRunning: () -> Unit,
    onSelectScenario: (NetworkMonitorScenario) -> Unit,
    onInjectAnomaly: () -> Unit,
    onToggleFilterSuspicious: () -> Unit,
    onToggleExpandEvent: (String) -> Unit,
    onToggleBlockEvent: (String) -> Unit,
    onInspectEndpoint: (NetworkConnectionEvent) -> Unit,
    onClearLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val pulseTransition = rememberInfiniteTransition(label = "net_monitor_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    val displayedEvents = if (state.filterSuspiciousOnly) {
        state.events.filter {
            it.status == NetworkConnectionStatus.Suspicious ||
                it.status == NetworkConnectionStatus.Flagged ||
                it.id in state.blockedIds
        }
    } else {
        state.events
    }

    val latestKb = state.trafficSamples.lastOrNull()?.kbPerSec?.toInt() ?: 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("network_monitor_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (state.flaggedCount > 0 && state.isRunning) {
                semantic.alert.copy(alpha = 0.55f)
            } else if (state.isRunning) {
                semantic.safe.copy(alpha = 0.45f)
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
                        imageVector = Icons.Rounded.Radar,
                        contentDescription = null,
                        tint = if (state.isRunning) semantic.safe else semantic.warning,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "শিক্ষামূলক নেটওয়ার্ক ল্যাব",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "সন্দেহজনক আউটবাউন্ড সংযোগের নমুনা ও অ্যানোমালি বিশ্লেষণ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .alpha(if (state.isRunning) pulseAlpha else 0.4f)
                            .clip(CircleShape)
                            .background(if (state.isRunning) semantic.safe else MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    StatusPill(
                        text = if (state.isRunning) "সক্রিয়" else "বিরতি",
                        contentColor = if (state.isRunning) semantic.safe else MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = if (state.isRunning) semantic.safeContainer else MaterialTheme.colorScheme.surfaceContainer,
                    )
                }
            }

            // Prominent Safety Simulation Mode Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = semantic.warningContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("network_monitor_simulation_banner"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Science,
                        contentDescription = "সিমুলেশন মোড",
                        tint = semantic.warning,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "সিমুলেশন মোড • শিক্ষামূলক উদাহরণ",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = semantic.warning,
                        )
                        Text(
                            text = "অ্যান্ড্রয়েড সাধারণ অ্যাপকে ব্যাকগ্রাউন্ড নেটওয়ার্ক প্যাকেট পড়ার অনুমতি দেয় না। এখানে কৃত্রিম (RFC-5737 ও .example) ডেটা দিয়ে স্পাইওয়্যার-ধরনের অ্যানোমালি শনাক্তকরণ শেখানো হচ্ছে—এটি আপনার ফোনের প্রকৃত ট্রাফিক নয়।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Live sparkline graph
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (semantic.isDark) Color(0xFF0A0F19) else MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "আউটবাউন্ড ট্রাফিক স্পাইক",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${latestKb.toBengaliDigits()} KB/ইভেন্ট",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (state.trafficSamples.lastOrNull()?.isAnomaly == true) {
                                semantic.alert
                            } else {
                                semantic.safe
                            },
                        )
                    }
                    NetworkTrafficSparkline(
                        samples = state.trafficSamples,
                        safeColor = semantic.safe,
                        alertColor = semantic.alert,
                        gridColor = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp),
                    )
                }
            }

            // Counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MonitorMetricTile(
                    label = "পরীক্ষিত",
                    value = state.totalInspected.toBengaliDigits(),
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                MonitorMetricTile(
                    label = "সন্দেহজনক",
                    value = (state.suspiciousCount + state.flaggedCount).toBengaliDigits(),
                    accent = if (state.flaggedCount > 0) semantic.alert else semantic.warning,
                    modifier = Modifier.weight(1f),
                )
                MonitorMetricTile(
                    label = "ব্লক (সিমু.)",
                    value = state.blockedIds.size.toBengaliDigits(),
                    accent = semantic.safe,
                    modifier = Modifier.weight(1f),
                )
            }

            // Alert banner on recent high-risk anomaly
            AnimatedVisibility(visible = !state.latestAlertBanner.isNullOrBlank()) {
                if (!state.latestAlertBanner.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = semantic.alertContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, semantic.alert.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "ঝুঁকি সতর্কতা",
                                tint = semantic.alert,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = state.latestAlertBanner,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Primary action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onToggleRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isRunning) semantic.warning else semantic.safe,
                        contentColor = if (semantic.isDark) Color(0xFF071316) else Color.White,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("network_monitor_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.isRunning) "বিরতি দিন" else "নমুনা স্ট্রিম চালু", maxLines = 1)
                }

                FilledTonalButton(
                    onClick = onInjectAnomaly,
                    modifier = Modifier.testTag("network_monitor_inject_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = semantic.alert,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("উদাহরণ অ্যালার্ট", maxLines = 1)
                }

                if (state.events.isNotEmpty()) {
                    IconButton(
                        onClick = onClearLog,
                        modifier = Modifier.testTag("network_monitor_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = "লগ মুছুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Scenario & filter chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                NetworkMonitorScenario.entries.forEach { scenario ->
                    FilterChip(
                        selected = state.scenario == scenario,
                        onClick = { onSelectScenario(scenario) },
                        label = { Text(scenario.label, maxLines = 1) },
                        modifier = Modifier.testTag("network_scenario_${scenario.name.lowercase()}"),
                    )
                }
                FilterChip(
                    selected = state.filterSuspiciousOnly,
                    onClick = onToggleFilterSuspicious,
                    label = { Text("শুধু ঝুঁকিপূর্ণ", maxLines = 1) },
                    modifier = Modifier.testTag("network_monitor_filter_suspicious"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Events list
            if (displayedEvents.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (state.filterSuspiciousOnly && state.events.isNotEmpty()) {
                            "এই মুহূর্তে কোনো সন্দেহজনক সংযোগ নেই।"
                        } else {
                            "শিক্ষামূলক নেটওয়ার্ক উদাহরণ দেখতে 'নমুনা স্ট্রিম চালু' বা 'উদাহরণ অ্যালার্ট' ট্যাপ করুন।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayedEvents.take(8).forEach { event ->
                        NetworkEventRow(
                            event = event,
                            isBlocked = event.id in state.blockedIds,
                            isExpanded = state.expandedEventId == event.id,
                            onToggleExpand = { onToggleExpandEvent(event.id) },
                            onToggleBlock = { onToggleBlockEvent(event.id) },
                            onInspect = { onInspectEndpoint(event) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NetworkTrafficSparkline(
    samples: List<TrafficSamplePoint>,
    safeColor: Color,
    alertColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val padH = 8.dp.toPx()
        val padV = 10.dp.toPx()
        val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
        val usableH = (size.height - padV * 2f).coerceAtLeast(1f)

        // Subtle horizontal radar grid lines
        listOf(0f, 0.5f, 1f).forEach { frac ->
            val y = padV + usableH * frac
            drawLine(
                color = gridColor.copy(alpha = 0.28f),
                start = Offset(padH, y),
                end = Offset(size.width - padH, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        if (samples.isEmpty()) return@Canvas

        val maxVal = (samples.maxOfOrNull { it.kbPerSec } ?: 500f).coerceAtLeast(400f) * 1.15f
        val points = samples.mapIndexed { idx, sample ->
            val x = if (samples.size == 1) {
                size.width / 2f
            } else {
                padH + usableW * (idx.toFloat() / (samples.size - 1).toFloat())
            }
            val norm = (sample.kbPerSec / maxVal).coerceIn(0.03f, 1f)
            val y = padV + usableH * (1f - norm)
            Triple(Offset(x, y), sample.isAnomaly, sample.kbPerSec)
        }

        if (points.size >= 2) {
            val linePath = Path().apply {
                moveTo(points.first().first.x, points.first().first.y)
                for (i in 1 until points.size) {
                    lineTo(points[i].first.x, points[i].first.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().first.x, size.height - padV)
                lineTo(points.first().first.x, size.height - padV)
                close()
            }
            val hasRecentAnomaly = samples.takeLast(5).any { it.isAnomaly }
            val lineColor = if (hasRecentAnomaly) alertColor else safeColor

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.34f), Color.Transparent),
                    startY = padV,
                    endY = size.height - padV,
                ),
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(
                    width = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        points.forEachIndexed { idx, (pt, isAnomaly, _) ->
            val isLatest = idx == points.lastIndex
            if (isAnomaly || isLatest) {
                drawCircle(
                    color = if (isAnomaly) alertColor else safeColor,
                    radius = if (isLatest) 4.5.dp.toPx() else 3.8.dp.toPx(),
                    center = pt,
                )
                if (isLatest) {
                    drawCircle(
                        color = Color.White,
                        radius = 1.8.dp.toPx(),
                        center = pt,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonitorMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NetworkEventRow(
    event: NetworkConnectionEvent,
    isBlocked: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleBlock: () -> Unit,
    onInspect: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val effectiveStatus = if (isBlocked) NetworkConnectionStatus.SimulatedBlocked else event.status
    val (accent, container, icon) = when (effectiveStatus) {
        NetworkConnectionStatus.Normal -> Triple(semantic.safe, semantic.safeContainer, Icons.Rounded.CheckCircle)
        NetworkConnectionStatus.Suspicious -> Triple(semantic.warning, semantic.warningContainer, Icons.Rounded.WarningAmber)
        NetworkConnectionStatus.Flagged -> Triple(semantic.alert, semantic.alertContainer, Icons.Rounded.ErrorOutline)
        NetworkConnectionStatus.SimulatedBlocked -> Triple(MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceContainerHigh, Icons.Rounded.Block)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("network_event_${event.id}")
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (!isBlocked && event.status == NetworkConnectionStatus.Flagged) {
                semantic.alert.copy(alpha = 0.45f)
            } else {
                Color.Transparent
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = effectiveStatus.label,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.appName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${event.endpoint}:${event.port}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    text = effectiveStatus.label,
                    contentColor = accent,
                    containerColor = container,
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${event.protocol} • ${if (event.isBackground) "ব্যাকগ্রাউন্ড" else "ফোরগ্রাউন্ড"} • ${event.bytesTransferredKb.toBengaliDigits()} KB",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = event.timestampLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (event.anomalyReasons.isEmpty()) {
                        Text(
                            text = "কোনো অস্বাভাবিক সংকেত পাওয়া যায়নি। ঝুঁকি স্কোর: ${event.riskScore.toBengaliDigits()}/১০০",
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.safe,
                        )
                    } else {
                        Text(
                            text = "শনাক্তকৃত অ্যানোমালি (স্কোর ${event.riskScore.toBengaliDigits()}/১০০):",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                        event.anomalyReasons.forEach { reason ->
                            Text(
                                text = "• $reason",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = onInspect,
                            modifier = Modifier.testTag("network_inspect_event_${event.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("লিংক পরীক্ষা")
                        }
                        if (event.status != NetworkConnectionStatus.Normal || isBlocked) {
                            TextButton(
                                onClick = onToggleBlock,
                                modifier = Modifier.testTag("network_block_event_${event.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Block,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isBlocked) "আনব্লক" else "ব্লক (সিমু.)")
                            }
                        }
                    }
                }
            }
        }
    }
}
