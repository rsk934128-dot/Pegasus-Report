package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AuditScorePoint
import com.example.ui.theme.LocalSemanticColors

@Composable
fun SecurityScoreTrendCard(
    history: List<AuditScorePoint>,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    val latestScore = history.lastOrNull()?.scorePercent ?: 0
    val firstScore = history.firstOrNull()?.scorePercent ?: latestScore
    val delta = latestScore - firstScore
    val deltaAccent = when {
        delta > 0 -> semantic.safe
        delta < 0 -> semantic.alert
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val deltaText = when {
        delta > 0 -> "+${delta.toBengaliDigits()}%"
        delta < 0 -> "${delta.toBengaliDigits()}%"
        else -> "স্থিতিশীল"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Timeline,
                        contentDescription = null,
                        tint = semantic.safe,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "নিরাপত্তা স্কোরের ধারা",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (history.size >= 2) {
                    StatusPill(
                        text = deltaText,
                        contentColor = deltaAccent,
                        containerColor = deltaAccent.copy(alpha = 0.14f),
                    )
                }
            }

            if (history.isEmpty()) {
                Text(
                    text = "স্কোরের ধারা দেখতে অন্তত একবার নিরাপত্তা যাচাই চালান।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val padH = 12.dp.toPx()
                    val padV = 12.dp.toPx()
                    val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
                    val usableH = (size.height - padV * 2f).coerceAtLeast(1f)

                    // Horizontal guide lines (50% and 100%)
                    drawLine(
                        color = gridColor.copy(alpha = 0.5f),
                        start = Offset(padH, padV),
                        end = Offset(size.width - padH, padV),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = gridColor.copy(alpha = 0.35f),
                        start = Offset(padH, padV + usableH / 2f),
                        end = Offset(size.width - padH, padV + usableH / 2f),
                        strokeWidth = 1.dp.toPx(),
                    )
                    drawLine(
                        color = gridColor.copy(alpha = 0.5f),
                        start = Offset(padH, size.height - padV),
                        end = Offset(size.width - padH, size.height - padV),
                        strokeWidth = 1.dp.toPx(),
                    )

                    val pts = history.mapIndexed { idx, point ->
                        val x = if (history.size == 1) {
                            size.width / 2f
                        } else {
                            padH + usableW * (idx.toFloat() / (history.size - 1).toFloat())
                        }
                        val normY = (point.scorePercent.coerceIn(0, 100) / 100f)
                        val y = padV + usableH * (1f - normY)
                        Offset(x, y)
                    }

                    if (pts.size >= 2) {
                        val linePath = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) {
                                lineTo(pts[i].x, pts[i].y)
                            }
                        }
                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(pts.last().x, size.height - padV)
                            lineTo(pts.first().x, size.height - padV)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    semantic.safe.copy(alpha = 0.35f),
                                    Color.Transparent,
                                ),
                                startY = padV,
                                endY = size.height - padV,
                            ),
                        )
                        drawPath(
                            path = linePath,
                            color = semantic.safe,
                            style = Stroke(
                                width = 2.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }

                    pts.forEachIndexed { idx, pt ->
                        val isLatest = idx == pts.lastIndex
                        drawCircle(
                            color = if (isLatest) semantic.safe else semantic.safe.copy(alpha = 0.8f),
                            radius = if (isLatest) 5.5.dp.toPx() else 3.5.dp.toPx(),
                            center = pt,
                        )
                        if (isLatest) {
                            drawCircle(
                                color = Color.White,
                                radius = 2.2.dp.toPx(),
                                center = pt,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = history.first().dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "মোট ${history.size.toBengaliDigits()} বার যাচাই • সর্বশেষ ${latestScore.toBengaliDigits()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = semantic.safe,
                    )
                    Text(
                        text = history.last().dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
