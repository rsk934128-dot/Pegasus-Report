package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CaseCategory
import com.example.data.CaseItem
import com.example.data.PegasusReportData
import com.example.data.ReportSubTab
import com.example.data.SecurityContentData
import com.example.ui.components.InteractiveQuizCard
import com.example.ui.components.PhishingChallengeCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.LocalSemanticColors

@Composable
fun ReportScreen(
    selectedSubTab: ReportSubTab,
    selectedCategory: CaseCategory,
    showBookmarkedOnly: Boolean,
    bookmarkedIds: Set<String>,
    glossaryQuery: String,
    quizQuestionIndex: Int,
    selectedQuizOptionIndex: Int?,
    quizScore: Int,
    quizCompleted: Boolean,
    bestQuizScore: Int,
    phishingScenarioIndex: Int,
    phishingUserGuessIsPhishing: Boolean?,
    phishingScore: Int,
    phishingCompleted: Boolean,
    bestPhishingScore: Int,
    onSelectSubTab: (ReportSubTab) -> Unit,
    onSelectCategory: (CaseCategory) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onGlossaryQueryChange: (String) -> Unit,
    onSelectQuizOption: (Int) -> Unit,
    onNextQuizQuestion: () -> Unit,
    onResetQuiz: () -> Unit,
    onSubmitPhishingGuess: (Boolean) -> Unit,
    onNextPhishingScenario: () -> Unit,
    onResetPhishingChallenge: () -> Unit,
    onSaveQuizScore: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    val filteredCases = remember(selectedCategory, showBookmarkedOnly, bookmarkedIds) {
        PegasusReportData.caseFiles.filter { item ->
            val categoryMatch = selectedCategory == CaseCategory.All || item.category == selectedCategory
            val bookmarkMatch = !showBookmarkedOnly || item.id in bookmarkedIds
            categoryMatch && bookmarkMatch
        }
    }

    val filteredGlossary = remember(glossaryQuery) {
        val q = glossaryQuery.trim()
        if (q.isEmpty()) {
            PegasusReportData.glossaryTerms
        } else {
            PegasusReportData.glossaryTerms.filter {
                it.term.contains(q, ignoreCase = true) ||
                    it.englishTerm.contains(q, ignoreCase = true) ||
                    it.definition.contains(q, ignoreCase = true)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "report_subtabs") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ReportSubTab.entries.forEachIndexed { index, subTab ->
                        SegmentedButton(
                            selected = selectedSubTab == subTab,
                            onClick = { onSelectSubTab(subTab) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ReportSubTab.entries.size,
                            ),
                            modifier = Modifier.testTag("report_subtab_${subTab.name.lowercase()}"),
                        ) {
                            Text(text = subTab.label, maxLines = 1)
                        }
                    }
                }
            }

            when (selectedSubTab) {
                ReportSubTab.Cases -> {
                    item(key = "cases_header") {
                        SectionHeader(
                            eyebrow = "তথ্যসূত্র ও কেস ফাইল",
                            title = "উল্লেখযোগ্য ঘটনা ও প্রতিক্রিয়া",
                            accentColor = semantic.warning,
                        )
                    }

                    item(key = "cases_filters") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            items(items = CaseCategory.entries, key = { it.name }) { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = { onSelectCategory(category) },
                                    label = { Text(category.label) },
                                    modifier = Modifier.testTag("case_filter_${category.name.lowercase()}"),
                                )
                            }
                            item(key = "bookmark_filter") {
                                FilterChip(
                                    selected = showBookmarkedOnly,
                                    onClick = onToggleBookmarkedOnly,
                                    label = { Text("সংরক্ষিত (${bookmarkedIds.size.toBengaliDigits()})") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (showBookmarkedOnly) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    modifier = Modifier.testTag("case_filter_bookmarked"),
                                )
                            }
                        }
                    }

                    if (filteredCases.isEmpty()) {
                        item(key = "cases_empty") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp),
                                    )
                                    Text(
                                        text = "কোনো সংরক্ষিত ঘটনা নেই",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "যেকোনো ঘটনার ডান পাশের বুকমার্ক আইকনে ট্যাপ করে সংরক্ষণ করুন।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        items(items = filteredCases, key = { it.id }) { caseItem ->
                            CaseFileCard(
                                item = caseItem,
                                isBookmarked = caseItem.id in bookmarkedIds,
                                onToggleBookmark = { onToggleBookmark(caseItem.id) },
                            )
                        }
                    }
                }

                ReportSubTab.Challenge -> {
                    item(key = "phishing_header") {
                        SectionHeader(
                            eyebrow = "বাস্তব অনুশীলন",
                            title = "ফিশিং শনাক্তকরণ চ্যালেঞ্জ",
                            accentColor = semantic.alert,
                            trailing = {
                                if (bestPhishingScore > 0) {
                                    StatusPill(
                                        text = "সেরা: ${bestPhishingScore.toBengaliDigits()}/${SecurityContentData.phishingScenarios.size.toBengaliDigits()}",
                                        contentColor = semantic.safe,
                                        containerColor = semantic.safeContainer,
                                    )
                                }
                            },
                        )
                    }

                    item(key = "phishing_card") {
                        PhishingChallengeCard(
                            scenarioIndex = phishingScenarioIndex,
                            userGuessIsPhishing = phishingUserGuessIsPhishing,
                            score = phishingScore,
                            completed = phishingCompleted,
                            bestScore = bestPhishingScore,
                            onSubmitGuess = onSubmitPhishingGuess,
                            onNext = onNextPhishingScenario,
                            onReset = onResetPhishingChallenge,
                        )
                    }

                    item(key = "quiz_header") {
                        Spacer(modifier = Modifier.height(6.dp))
                        SectionHeader(
                            eyebrow = "জ্ঞান যাচাই",
                            title = "সচেতনতা কুইজ",
                            accentColor = semantic.safe,
                            trailing = {
                                if (bestQuizScore > 0) {
                                    StatusPill(
                                        text = "সেরা: ${bestQuizScore.toBengaliDigits()}/${PegasusReportData.quizQuestions.size.toBengaliDigits()}",
                                        contentColor = semantic.warning,
                                        containerColor = semantic.warningContainer,
                                    )
                                }
                            },
                        )
                    }

                    item(key = "quiz_card") {
                        InteractiveQuizCard(
                            bestFullScore = bestQuizScore,
                            onSaveFullQuizScore = onSaveQuizScore,
                        )
                    }
                }

                ReportSubTab.Glossary -> {
                    item(key = "glossary_header") {
                        SectionHeader(
                            eyebrow = "সহজ অভিধান",
                            title = "মূল পরিভাষা",
                            accentColor = MaterialTheme.colorScheme.primary,
                        )
                    }

                    item(key = "glossary_search") {
                        OutlinedTextField(
                            value = glossaryQuery,
                            onValueChange = onGlossaryQueryChange,
                            placeholder = { Text("পরিভাষা খুঁজুন (যেমন: জিরো-ক্লিক, র‍্যাম)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                )
                            },
                            trailingIcon = {
                                if (glossaryQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onGlossaryQueryChange("") },
                                        modifier = Modifier.testTag("glossary_clear_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "মুছে ফেলুন",
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("glossary_search_input"),
                        )
                    }

                    items(items = filteredGlossary, key = { it.id }) { term ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = term.term,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = term.englishTerm,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Text(
                                    text = term.definition,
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
}

@Composable
private fun CaseFileCard(
    item: CaseItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    val (accent, container) = when (item.category) {
        CaseCategory.Attack -> semantic.alert to semantic.alertContainer
        CaseCategory.Research -> semantic.warning to semantic.warningContainer
        CaseCategory.Action -> semantic.safe to semantic.safeContainer
        CaseCategory.All -> semantic.safe to semantic.safeContainer
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = item.yearBadge,
                        contentColor = accent,
                        containerColor = container,
                    )
                    Text(
                        text = item.impactLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_case_${item.id}"),
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isBookmarked) "সংরক্ষণ বাতিল করুন" else "সংরক্ষণ করুন",
                        tint = if (isBookmarked) semantic.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.titleSmall,
                color = accent,
            )
            Text(
                text = item.details,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
