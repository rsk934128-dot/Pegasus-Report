package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppTab
import com.example.data.AudioBriefingState
import com.example.data.AudioSection
import com.example.data.MetricHighlight
import com.example.data.PegasusReportData
import com.example.data.SurveillanceIconKey
import com.example.data.SurveillanceVector
import com.example.ui.components.AudioBriefingCard
import com.example.ui.components.ReportDrawableImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TransparencyAndSourcesCard
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverviewScreen(
    selectedVector: SurveillanceVector?,
    audioState: AudioBriefingState,
    onSelectAudioSection: (AudioSection) -> Unit,
    onToggleAudioPlayback: () -> Unit,
    onCycleAudioSpeed: () -> Unit,
    onVectorClick: (SurveillanceVector) -> Unit,
    onDismissVector: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Editorial Hero Banner
            item(key = "hero") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.outlineVariant,
                                semantic.safe.copy(alpha = 0.35f),
                            )
                        ),
                    ),
                    tonalElevation = 2.dp,
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ReportDrawableImage(
                            drawableRes = R.drawable.img_hero_pegasus,
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFF090D14).copy(alpha = 0.25f),
                                            Color(0xFF090D14).copy(alpha = 0.72f),
                                            Color(0xFF090D14).copy(alpha = 0.96f),
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                        ) {
                            StatusPill(
                                text = stringResource(R.string.hero_badge),
                                contentColor = Color(0xFFFFB3BC),
                                containerColor = Color(0xFF3A1219).copy(alpha = 0.9f),
                                showDot = true,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD6DEEA),
                            )
                        }
                    }
                }
            }

            // Key Metrics Strip
            item(key = "metrics") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PegasusReportData.keyMetrics.forEach { metric ->
                        MetricStatCard(
                            metric = metric,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Bengali Audio Narration Bar
            item(key = "audio_briefing") {
                AudioBriefingCard(
                    audioState = audioState,
                    onSelectSection = onSelectAudioSection,
                    onTogglePlayStop = onToggleAudioPlayback,
                    onCycleSpeed = onCycleAudioSpeed,
                )
            }

            // Executive Summary Card
            item(key = "summary") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = semantic.alertContainer,
                                shape = CircleShape,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Radar,
                                    contentDescription = null,
                                    tint = semantic.alert,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "মূল সারসংক্ষেপ",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ইসরায়েলি প্রতিষ্ঠান এনএসও গ্রুপ-এর তৈরি আলোচিত নজরদারি স্পাইওয়্যার পেগাসাস অ্যান্ড্রয়েড ও আইওএস উভয় ডিভাইসেই অনুপ্রবেশ করতে সক্ষম। এটি একটি সাধারণ স্মার্টফোনকে সার্বক্ষণিক নজরদারির যন্ত্রে পরিণত করতে পারে।",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FilledTonalButton(
                                onClick = { onNavigateTab(AppTab.Mechanics) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cta_explore_zero_click"),
                            ) {
                                Text("জিরো-ক্লিক কৌশল")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Button(
                                onClick = { onNavigateTab(AppTab.Defense) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = semantic.safe,
                                    contentColor = if (semantic.isDark) Color(0xFF042622) else Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cta_device_audit"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("সুরক্ষা যাচাই")
                            }
                        }
                    }
                }
            }

            // Surveillance Capabilities Matrix
            item(key = "surveillance_header") {
                SectionHeader(
                    eyebrow = "নজরদারি ও তথ্য চুরি",
                    title = "পেগাসাস যা করতে পারে",
                    accentColor = semantic.alert,
                )
            }

            item(key = "surveillance_grid") {
                val vectors = PegasusReportData.surveillanceVectors
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SurveillanceCard(
                            vector = vectors[0],
                            onClick = { onVectorClick(vectors[0]) },
                            modifier = Modifier.weight(1f),
                        )
                        SurveillanceCard(
                            vector = vectors[1],
                            onClick = { onVectorClick(vectors[1]) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SurveillanceCard(
                            vector = vectors[2],
                            onClick = { onVectorClick(vectors[2]) },
                            modifier = Modifier.weight(1f),
                        )
                        SurveillanceCard(
                            vector = vectors[3],
                            onClick = { onVectorClick(vectors[3]) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Global Controversy & Response Editorial Card
            item(key = "controversy") {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 8 },
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column {
                            ReportDrawableImage(
                                drawableRes = R.drawable.img_dossier_shield,
                                contentDescription = stringResource(R.string.cd_dossier_art),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f),
                            )
                            Column(modifier = Modifier.padding(18.dp)) {
                                StatusPill(
                                    text = "বিতর্ক ও বৈশ্বিক প্রতিক্রিয়া",
                                    contentColor = semantic.warning,
                                    containerColor = semantic.warningContainer,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "দাবি বনাম বাস্তব অভিযোগ",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "সন্ত্রাস ও অপরাধ দমনের উদ্দেশ্যে তৈরির দাবি থাকলেও বাস্তবে সাংবাদিক, মানবাধিকার কর্মী, বিরোধী রাজনীতিবিদ ও এমনকি স্পেনের প্রধানমন্ত্রী পেদ্রো সানচেজসহ কয়েকজন মন্ত্রীর ফোন হ্যাক করার অভিযোগ উঠে এসেছে।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ResponseMiniCard(
                                        icon = Icons.Outlined.Security,
                                        title = "যুক্তরাষ্ট্রের পদক্ষেপ",
                                        body = "এনএসও গ্রুপকে কালো তালিকাভুক্ত করেছে",
                                        accentColor = semantic.warning,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ResponseMiniCard(
                                        icon = Icons.Outlined.Gavel,
                                        title = "মেটার অবস্থান",
                                        body = "হোয়াটসঅ্যাপ হামলায় আইনি পদক্ষেপ",
                                        accentColor = semantic.safe,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Transparency Matrix & Verified Sources
            item(key = "transparency_sources") {
                TransparencyAndSourcesCard()
            }
        }
    }

    if (selectedVector != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissVector,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            VectorDetailSheetContent(
                vector = selectedVector,
                onGoToDefense = {
                    onDismissVector()
                    onNavigateTab(AppTab.Defense)
                },
                onClose = onDismissVector,
            )
        }
    }
}

@Composable
private fun MetricStatCard(
    metric: MetricHighlight,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val accent = if (metric.accentType == "warning") semantic.warning else semantic.alert
    val container = if (metric.accentType == "warning") semantic.warningContainer else semantic.alertContainer

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(container)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = metric.value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = metric.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metric.subLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun SurveillanceCard(
    vector: SurveillanceVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val icon = vector.iconKey.toIcon()

    Surface(
        modifier = modifier
            .testTag("vector_card_${vector.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                Surface(
                    color = semantic.alertContainer,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = vector.title,
                        tint = semantic.alert,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = vector.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = vector.shortSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
            )
            Text(
                text = "বিস্তারিত দেখুন",
                style = MaterialTheme.typography.labelMedium,
                color = semantic.alert,
            )
        }
    }
}

@Composable
private fun ResponseMiniCard(
    icon: ImageVector,
    title: String,
    body: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun VectorDetailSheetContent(
    vector: SurveillanceVector,
    onGoToDefense: () -> Unit,
    onClose: () -> Unit,
) {
    val semantic = LocalSemanticColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = semantic.alertContainer,
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = vector.iconKey.toIcon(),
                    contentDescription = vector.title,
                    tint = semantic.alert,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(24.dp),
                )
            }
            Column {
                StatusPill(
                    text = vector.severityLabel,
                    contentColor = semantic.alert,
                    containerColor = semantic.alertContainer,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = vector.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Text(
            text = vector.detail,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
            color = semantic.warningContainer,
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = semantic.warning,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = vector.riskNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Surface(
            color = semantic.safeContainer,
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = semantic.safe,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = vector.mitigation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = onClose,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sheet_close_button"),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Button(
                onClick = onGoToDefense,
                colors = ButtonDefaults.buttonColors(
                    containerColor = semantic.safe,
                    contentColor = if (semantic.isDark) Color(0xFF042622) else Color.White,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("sheet_go_defense_button"),
            ) {
                Text("সুরক্ষা চেকলিস্ট")
            }
        }
    }
}

private fun SurveillanceIconKey.toIcon(): ImageVector = when (this) {
    SurveillanceIconKey.Messages -> Icons.AutoMirrored.Outlined.Message
    SurveillanceIconKey.Calls -> Icons.Outlined.Call
    SurveillanceIconKey.CameraMic -> Icons.Outlined.Videocam
    SurveillanceIconKey.Location -> Icons.Outlined.LocationOn
}
