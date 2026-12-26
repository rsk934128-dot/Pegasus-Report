package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSemanticColors
import kotlinx.coroutines.launch

private data class TourSlide(
    val badge: String,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val accentHexType: String,
)

private val TOUR_SLIDES = listOf(
    TourSlide(
        badge = "ধাপ ১ • সচেতনতা",
        title = "জিরো-ক্লিক নজরদারি বুঝুন",
        body = "পেগাসাসের মতো স্পাইওয়্যার কীভাবে কোনো ক্লিক বা কল রিসিভ ছাড়াই ডিভাইসে প্রবেশ করে এবং অডিও প্রতিবেদনে পুরো বিশ্লেষণ শুনুন।",
        icon = Icons.Rounded.Radar,
        accentHexType = "alert",
    ),
    TourSlide(
        badge = "ধাপ ২ • অফলাইন যাচাই",
        title = "লিংক ও ডিভাইস নিরাপত্তা পরীক্ষা",
        body = "যেকোনো সন্দেহজনক এসএমএস বা লিংক অফলাইনে যাচাই করুন এবং আপনার ফোনের ওএস, প্যাচ, পারমিশন ও ডিবাগিং অবস্থা এক নজরে দেখুন।",
        icon = Icons.Rounded.Link,
        accentHexType = "warning",
    ),
    TourSlide(
        badge = "ধাপ ৩ • প্রতিরোধ",
        title = "নিয়মিত রিস্টার্ট ও জরুরি প্রোটোকল",
        body = "র‍্যাম-ভিত্তিক ঝুঁকি কমাতে সাপ্তাহিক রিস্টার্ট রিমাইন্ডার চালু করুন এবং সন্দেহ হলে ৬ ধাপের জরুরি সাড়া নির্দেশিকা অনুসরণ করুন।",
        icon = Icons.Rounded.RestartAlt,
        accentHexType = "safe",
    ),
)

@Composable
fun OnboardingTourDialog(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current
    val pagerState = rememberPagerState(pageCount = { TOUR_SLIDES.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == TOUR_SLIDES.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06090F).copy(alpha = 0.88f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_tour_card"),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        semantic.alert.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.outlineVariant,
                        semantic.safe.copy(alpha = 0.45f),
                    )
                ),
            ),
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "পেগাসাস রিপোর্ট",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.testTag("onboarding_skip_button"),
                    ) {
                        Text("এড়িয়ে যান")
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    val slide = TOUR_SLIDES[page]
                    val (accent, container) = when (slide.accentHexType) {
                        "alert" -> semantic.alert to semantic.alertContainer
                        "warning" -> semantic.warning to semantic.warningContainer
                        else -> semantic.safe to semantic.safeContainer
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = container,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        ) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = slide.title,
                                tint = accent,
                                modifier = Modifier
                                    .padding(20.dp)
                                    .size(40.dp),
                            )
                        }
                        StatusPill(
                            text = slide.badge,
                            contentColor = accent,
                            containerColor = container,
                        )
                        Text(
                            text = slide.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = slide.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(TOUR_SLIDES.size) { idx ->
                        val active = idx == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(7.dp)
                                .width(if (active) 24.dp else 7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (active) semantic.safe else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLastPage) semantic.safe else MaterialTheme.colorScheme.primary,
                        contentColor = if (isLastPage && semantic.isDark) Color(0xFF042622) else Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_next_button"),
                ) {
                    Text(if (isLastPage) "শুরু করুন" else "পরবর্তী")
                    if (!isLastPage) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
