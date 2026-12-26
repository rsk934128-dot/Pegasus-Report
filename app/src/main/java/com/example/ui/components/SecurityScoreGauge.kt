package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSemanticColors

@Composable
fun SecurityScoreGauge(
    scorePercent: Int,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val activeColor = when {
        scorePercent >= 80 -> semantic.safe
        scorePercent >= 55 -> semantic.warning
        else -> semantic.alert
    }

    val animatedSweep by animateFloatAsState(
        targetValue = (scorePercent.coerceIn(0, 100) / 100f) * 240f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "score_sweep",
    )

    Box(
        modifier = modifier.size(124.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(124.dp)) {
            val strokeWidth = 11.dp.toPx()
            val inset = strokeWidth / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = activeColor,
                startAngle = 150f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${scorePercent.toBengaliDigits()}%",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = activeColor,
            )
            Text(
                text = "স্কোর",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
