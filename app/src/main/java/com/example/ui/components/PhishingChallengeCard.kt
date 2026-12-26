package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SecurityContentData
import com.example.ui.theme.LocalSemanticColors

@Composable
fun PhishingChallengeCard(
    scenarioIndex: Int,
    userGuessIsPhishing: Boolean?,
    score: Int,
    completed: Boolean,
    bestScore: Int,
    onSubmitGuess: (Boolean) -> Unit,
    onNext: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val scenarios = SecurityContentData.phishingScenarios

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        AnimatedContent(
            targetState = completed,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "phishing_challenge_state",
        ) { isDone ->
            if (isDone) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = semantic.warning,
                        modifier = Modifier.size(44.dp),
                    )
                    Text(
                        text = "ফলাফল: ${score.toBengaliDigits()} / ${scenarios.size.toBengaliDigits()}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (score >= 5) {
                            "দারুণ! আপনি সন্দেহজনক স্পিয়ার ফিশিং বার্তাগুলো নিখুঁতভাবে শনাক্ত করেছেন।"
                        } else {
                            "ভালো অনুশীলন! লিংক, ডোমেইন ও জরুরি চাপের শব্দগুলো ভালোভাবে খেয়াল করুন।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (bestScore > 0) {
                        StatusPill(
                            text = "সেরা স্কোর: ${bestScore.toBengaliDigits()}/${scenarios.size.toBengaliDigits()}",
                            contentColor = semantic.safe,
                            containerColor = semantic.safeContainer,
                        )
                    }
                    Button(
                        onClick = onReset,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.safe,
                            contentColor = if (semantic.isDark) Color(0xFF042622) else Color.White,
                        ),
                        modifier = Modifier.testTag("phishing_restart_button"),
                    ) {
                        Text("আবার খেলুন")
                    }
                }
            } else {
                val scenario = scenarios[scenarioIndex.coerceIn(0, scenarios.lastIndex)]
                val answered = userGuessIsPhishing != null
                val wasCorrect = answered && userGuessIsPhishing == scenario.isPhishing

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.MarkEmailUnread,
                                contentDescription = null,
                                tint = semantic.alert,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "বার্তা ${(scenarioIndex + 1).toBengaliDigits()} / ${scenarios.size.toBengaliDigits()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = semantic.alert,
                            )
                        }
                        StatusPill(
                            text = "স্কোর: ${score.toBengaliDigits()}",
                            contentColor = semantic.warning,
                            containerColor = semantic.warningContainer,
                        )
                    }

                    // Simulated message bubble
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            when {
                                answered && scenario.isPhishing -> semantic.alert.copy(alpha = 0.6f)
                                answered && !scenario.isPhishing -> semantic.safe.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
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
                                Text(
                                    text = scenario.sender,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${scenario.channel} • ${scenario.timestampLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = scenario.messageBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (scenario.previewLink != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (answered && scenario.isPhishing) semantic.alert
                                        else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Link,
                                            contentDescription = null,
                                            tint = if (answered && scenario.isPhishing) semantic.alert else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = scenario.previewLink,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (answered && scenario.isPhishing) semantic.alert else MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!answered) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { onSubmitGuess(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("phishing_guess_safe"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = semantic.safe,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("নিরাপদ")
                            }
                            Button(
                                onClick = { onSubmitGuess(true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = semantic.alert,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("phishing_guess_phishing"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GppBad,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ফিশিং!")
                            }
                        }
                    } else {
                        val feedbackAccent = if (wasCorrect) semantic.safe else semantic.alert
                        val feedbackContainer = if (wasCorrect) semantic.safeContainer else semantic.alertContainer
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = feedbackContainer,
                            border = BorderStroke(1.dp, feedbackAccent.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (wasCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.GppBad,
                                        contentDescription = null,
                                        tint = feedbackAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (wasCorrect) {
                                            "সঠিক সিদ্ধান্ত!"
                                        } else {
                                            if (scenario.isPhishing) "সতর্কতা: এটি ফিশিং বার্তা ছিল" else "এটি আসলে নিরাপদ বার্তা ছিল"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = feedbackAccent,
                                    )
                                }
                                Text(
                                    text = scenario.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (scenario.redFlags.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "শনাক্ত করা ঝুঁকির চিহ্ন:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = semantic.alert,
                                    )
                                    scenario.redFlags.forEach { flag ->
                                        Text(
                                            text = "• $flag",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onNext,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phishing_next_button"),
                        ) {
                            Text(
                                if (scenarioIndex >= scenarios.lastIndex) "ফলাফল দেখুন" else "পরবর্তী বার্তা"
                            )
                        }
                    }
                }
            }
        }
    }
}
