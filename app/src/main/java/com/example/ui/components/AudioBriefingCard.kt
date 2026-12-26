package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AudioBriefingState
import com.example.data.AudioSection
import com.example.ui.theme.LocalSemanticColors

@Composable
fun AudioBriefingCard(
    audioState: AudioBriefingState,
    onSelectSection: (AudioSection) -> Unit,
    onTogglePlayStop: () -> Unit,
    onCycleSpeed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val accent = if (audioState.isPlaying) semantic.safe else MaterialTheme.colorScheme.primary
    val borderBrush = Brush.horizontalGradient(
        colors = if (audioState.isPlaying) {
            listOf(semantic.safe.copy(alpha = 0.7f), semantic.safe.copy(alpha = 0.18f))
        } else {
            listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), MaterialTheme.colorScheme.outlineVariant)
        }
    )

    val speedLabel = when {
        audioState.speechRate < 0.95f -> "০.৮৫x"
        audioState.speechRate > 1.15f -> "১.২৫x"
        else -> "১.০x"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = 1.dp,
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (audioState.isPlaying) semantic.safeContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.Headphones,
                            contentDescription = "বাংলা অডিও প্রতিবেদন",
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "বাংলা অডিও প্রতিবেদন",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = when {
                                audioState.isUnavailable -> "অডিও সুবিধা উপলব্ধ নয়"
                                audioState.isPlaying -> "শোনা হচ্ছে: ${audioState.selectedSection.label}"
                                !audioState.isReady -> "অডিও ইঞ্জিন প্রস্তুত হচ্ছে…"
                                else -> "অফলাইন ভয়েস সারসংক্ষেপ শুনুন"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (audioState.isPlaying) semantic.safe else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onCycleSpeed,
                        modifier = Modifier.testTag("audio_speed_button"),
                    ) {
                        Text(
                            text = speedLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = onTogglePlayStop,
                        enabled = audioState.isReady && !audioState.isUnavailable,
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("audio_play_stop_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "থামান" else "শুনুন",
                                tint = if (audioState.isPlaying && semantic.isDark) Color(0xFF042622) else Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AudioSection.entries.forEach { section ->
                    FilterChip(
                        selected = audioState.selectedSection == section,
                        onClick = { onSelectSection(section) },
                        label = { Text(section.label, maxLines = 1) },
                        modifier = Modifier.testTag("audio_section_${section.name.lowercase()}"),
                    )
                }
            }

            AnimatedVisibility(visible = audioState.isPlaying) {
                AudioEqualizerStrip(
                    color = semantic.safe,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp),
                )
            }

            if (!audioState.statusMessage.isNullOrBlank()) {
                Text(
                    text = audioState.statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.warning,
                )
            }
        }
    }
}

@Composable
private fun AudioEqualizerStrip(
    color: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "eq_phase",
    )

    Canvas(modifier = modifier) {
        val barCount = 24
        val gap = 4.dp.toPx()
        val totalGap = gap * (barCount - 1)
        val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(2f)

        for (i in 0 until barCount) {
            val factor = kotlin.math.abs(kotlin.math.sin((i * 0.6f) + phase * kotlin.math.PI.toFloat()))
            val barHeight = (size.height * (0.25f + 0.75f * factor)).coerceAtLeast(4f)
            val x = i * (barWidth + gap)
            val y = (size.height - barHeight) / 2f
            drawRoundRect(
                color = color.copy(alpha = 0.45f + 0.5f * factor),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}
