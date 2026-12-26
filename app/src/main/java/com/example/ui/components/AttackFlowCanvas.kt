package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AttackFlowStep
import com.example.ui.theme.LocalSemanticColors

@Composable
fun AttackFlowVisualizer(
    steps: List<AttackFlowStep>,
    activeStepIndex: Int,
    accentColor: Color,
    onStepSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val trackBg = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val safeColor = semantic.safe

    val targetProgress = if (steps.size > 1) {
        activeStepIndex.toFloat() / (steps.size - 1).toFloat()
    } else {
        1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "flow_progress",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_radius",
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse_alpha",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            val count = steps.size.coerceAtLeast(1)
            val horizontalPadding = 28.dp.toPx()
            val usableWidth = (size.width - horizontalPadding * 2f).coerceAtLeast(1f)
            val centerY = size.height / 2f

            fun nodeX(index: Int): Float {
                return if (count == 1) size.width / 2f
                else horizontalPadding + usableWidth * (index.toFloat() / (count - 1).toFloat())
            }

            // Base dashed track
            drawLine(
                color = trackBg,
                start = Offset(horizontalPadding, centerY),
                end = Offset(size.width - horizontalPadding, centerY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
            )

            // Active progress line
            val progressEndX = horizontalPadding + usableWidth * animatedProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(safeColor.copy(alpha = 0.7f), accentColor),
                    startX = horizontalPadding,
                    endX = progressEndX.coerceAtLeast(horizontalPadding + 1f),
                ),
                start = Offset(horizontalPadding, centerY),
                end = Offset(progressEndX, centerY),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Nodes
            for (i in 0 until count) {
                val cx = nodeX(i)
                val center = Offset(cx, centerY)
                val isCompleted = i < activeStepIndex
                val isActive = i == activeStepIndex

                if (isActive) {
                    drawCircle(
                        color = accentColor.copy(alpha = pulseAlpha),
                        radius = 12.dp.toPx() * pulseRadius,
                        center = center,
                    )
                }

                drawCircle(
                    color = when {
                        isActive -> accentColor
                        isCompleted -> accentColor.copy(alpha = 0.85f)
                        else -> surfaceColor
                    },
                    radius = if (isActive) 13.dp.toPx() else 9.5.dp.toPx(),
                    center = center,
                )

                drawCircle(
                    color = when {
                        isActive -> Color.White.copy(alpha = 0.9f)
                        isCompleted -> accentColor
                        else -> trackBg
                    },
                    radius = if (isActive) 13.dp.toPx() else 9.5.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )

                if (isActive) {
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = center,
                    )
                }
            }
        }

        // Interactive labels (48.dp minimum touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            steps.forEachIndexed { index, step ->
                val isActive = index == activeStepIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onStepSelected(index) }
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = (index + 1).toBengaliDigits(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = step.shortLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        ),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (index < steps.lastIndex) {
                    Spacer(modifier = Modifier.width(2.dp))
                }
            }
        }
    }
}
