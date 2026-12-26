package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PegasusReportData
import com.example.data.QuizCategory
import com.example.data.QuizDifficulty
import com.example.data.QuizQuestion
import com.example.ui.theme.LocalSemanticColors

private data class MissedQuizRecord(
    val question: QuizQuestion,
    val selectedOptionIndex: Int,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveQuizCard(
    bestFullScore: Int,
    onSaveFullQuizScore: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    var selectedCategoryName by rememberSaveable { mutableStateOf(QuizCategory.All.name) }
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<Int?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var streak by rememberSaveable { mutableIntStateOf(0) }
    var showHint by rememberSaveable { mutableStateOf(false) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var showMissedReview by rememberSaveable { mutableStateOf(false) }
    val missedRecords = remember { mutableStateListOf<MissedQuizRecord>() }

    val selectedCategory = remember(selectedCategoryName) {
        QuizCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: QuizCategory.All
    }
    val questions = remember(selectedCategory) {
        if (selectedCategory == QuizCategory.All) {
            PegasusReportData.quizQuestions
        } else {
            PegasusReportData.quizQuestions.filter { it.category == selectedCategory }
        }
    }

    fun resetQuizSession() {
        currentIndex = 0
        selectedOption = null
        score = 0
        streak = 0
        showHint = false
        completed = false
        showMissedReview = false
        missedRecords.clear()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_quiz_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Category filter chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                QuizCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            if (selectedCategory != category) {
                                selectedCategoryName = category.name
                                resetQuizSession()
                            }
                        },
                        label = { Text(category.label, maxLines = 1) },
                        modifier = Modifier.testTag("quiz_category_${category.name.lowercase()}"),
                    )
                }
            }

            AnimatedContent(
                targetState = completed,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "interactive_quiz_state",
            ) { isDone ->
                if (isDone) {
                    val total = questions.size.coerceAtLeast(1)
                    val percent = (score * 100) / total
                    val (rankLabel, rankAccent, rankContainer) = when {
                        percent >= 80 -> Triple("সাইবার সুরক্ষা বিশেষজ্ঞ", semantic.safe, semantic.safeContainer)
                        percent >= 50 -> Triple("সচেতন ব্যবহারকারী", semantic.warning, semantic.warningContainer)
                        else -> Triple("আরও অনুশীলন প্রয়োজন", semantic.alert, semantic.alertContainer)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = rankAccent,
                            modifier = Modifier.size(48.dp),
                        )
                        StatusPill(
                            text = rankLabel,
                            contentColor = rankAccent,
                            containerColor = rankContainer,
                        )
                        Text(
                            text = "আপনার স্কোর: ${score.toBengaliDigits()} / ${questions.size.toBengaliDigits()} (${percent.toBengaliDigits()}%)",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        if (selectedCategory == QuizCategory.All && bestFullScore > 0) {
                            Text(
                                text = "সর্বোচ্চ স্কোর: ${bestFullScore.toBengaliDigits()} / ${PegasusReportData.quizQuestions.size.toBengaliDigits()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = semantic.safe,
                            )
                        }
                        Text(
                            text = when {
                                percent >= 80 -> "চমৎকার! পেগাসাস, জিরো-ক্লিক দুর্বলতা ও মোবাইল সুরক্ষা সম্পর্কে আপনার ধারণা অত্যন্ত স্পষ্ট।"
                                percent >= 50 -> "ভালো চেষ্টা! নিচে ভুল উত্তরগুলো দেখে নিলে পরবর্তী চেষ্টায় আরও ভালো করবেন।"
                                else -> "সচেতনতা বাড়াতে সারসংক্ষেপ ও কৌশল ট্যাবের ল্যাবগুলো দেখে আবার কুইজটি দিন।"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )

                        if (missedRecords.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = { showMissedReview = !showMissedReview },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_toggle_review_button"),
                            ) {
                                Text("ভুল উত্তর পর্যালোচনা (${missedRecords.size.toBengaliDigits()}টি)")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = if (showMissedReview) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            AnimatedVisibility(visible = showMissedReview) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    missedRecords.forEach { rec ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            border = BorderStroke(1.dp, semantic.alert.copy(alpha = 0.35f)),
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = rec.question.question,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = "আপনার উত্তর: ${rec.question.options[rec.selectedOptionIndex]}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = semantic.alert,
                                                )
                                                Text(
                                                    text = "সঠিক উত্তর: ${rec.question.options[rec.question.correctIndex]}",
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = semantic.safe,
                                                )
                                                Text(
                                                    text = rec.question.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { resetQuizSession() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = semantic.safe,
                                contentColor = if (semantic.isDark) Color(0xFF042622) else Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_restart_button"),
                        ) {
                            Text("আবার শুরু করুন")
                        }
                    }
                } else {
                    val safeIdx = currentIndex.coerceIn(0, questions.lastIndex)
                    val question = questions[safeIdx]
                    val answered = selectedOption != null
                    val progress = (safeIdx + if (answered) 1 else 0).toFloat() / questions.size.coerceAtLeast(1)

                    val (diffAccent, diffContainer) = when (question.difficulty) {
                        QuizDifficulty.Easy -> semantic.safe to semantic.safeContainer
                        QuizDifficulty.Medium -> semantic.warning to semantic.warningContainer
                        QuizDifficulty.Hard -> semantic.alert to semantic.alertContainer
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Top metadata & streak row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    tint = semantic.safe,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "প্রশ্ন ${(safeIdx + 1).toBengaliDigits()} / ${questions.size.toBengaliDigits()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = semantic.safe,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (streak >= 2) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "সঠিক উত্তরের ধারা",
                                            tint = semantic.warning,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = streak.toBengaliDigits(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = semantic.warning,
                                        )
                                    }
                                }
                                StatusPill(
                                    text = "স্কোর: ${score.toBengaliDigits()}",
                                    contentColor = semantic.warning,
                                    containerColor = semantic.warningContainer,
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            color = semantic.safe,
                            trackColor = MaterialTheme.colorScheme.outlineVariant,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )

                        // Topic & Difficulty Pills + Optional Hint
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    text = question.category.label,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                )
                                StatusPill(
                                    text = question.difficulty.label,
                                    contentColor = diffAccent,
                                    containerColor = diffContainer,
                                )
                            }
                            if (question.hint.isNotBlank() && !answered) {
                                TextButton(
                                    onClick = { showHint = !showHint },
                                    modifier = Modifier.testTag("quiz_hint_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lightbulb,
                                        contentDescription = null,
                                        tint = semantic.warning,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (showHint) "লুকান" else "ইঙ্গিত")
                                }
                            }
                        }

                        AnimatedVisibility(visible = showHint && question.hint.isNotBlank() && !answered) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = semantic.warningContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = "ইঙ্গিত: ${question.hint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                )
                            }
                        }

                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.options.forEachIndexed { idx, option ->
                                val isSelected = idx == selectedOption
                                val isCorrect = idx == question.correctIndex
                                val borderColor = when {
                                    answered && isCorrect -> semantic.safe
                                    answered && isSelected && !isCorrect -> semantic.alert
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                val bgColor = when {
                                    answered && isCorrect -> semantic.safeContainer
                                    answered && isSelected && !isCorrect -> semantic.alertContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainer
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_option_$idx")
                                        .clickable(enabled = !answered) {
                                            selectedOption = idx
                                            showHint = false
                                            if (idx == question.correctIndex) {
                                                score += 1
                                                streak += 1
                                            } else {
                                                streak = 0
                                                missedRecords.add(MissedQuizRecord(question, idx))
                                            }
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.dp, borderColor),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isSelected || (answered && isCorrect)) {
                                                    FontWeight.SemiBold
                                                } else {
                                                    FontWeight.Normal
                                                }
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (answered && isCorrect) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "সঠিক",
                                                tint = semantic.safe,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        } else if (answered && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "ভুল",
                                                tint = semantic.alert,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (answered) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                )
                            }
                            Button(
                                onClick = {
                                    if (safeIdx >= questions.lastIndex) {
                                        completed = true
                                        if (selectedCategory == QuizCategory.All) {
                                            onSaveFullQuizScore(score)
                                        }
                                    } else {
                                        currentIndex = safeIdx + 1
                                        selectedOption = null
                                        showHint = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button"),
                            ) {
                                Text(if (safeIdx >= questions.lastIndex) "ফলাফল দেখুন" else "পরবর্তী প্রশ্ন")
                            }
                        }
                    }
                }
            }
        }
    }
}
