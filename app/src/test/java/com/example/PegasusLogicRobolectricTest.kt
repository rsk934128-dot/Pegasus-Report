package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeviceSecurityAuditor
import com.example.data.LinkScanHistoryItem
import com.example.data.PegasusReportData
import com.example.data.PreferencesRepository
import com.example.data.RiskLevel
import com.example.data.SecurityContentData
import com.example.security.SafetyCardExporter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PegasusLogicRobolectricTest {

    @Test
    fun deviceSecurityAuditor_returnsSixChecksAndValidScore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val summary = DeviceSecurityAuditor.runAudit(context)
        assertEquals(6, summary.totalCount)
        assertEquals(6, summary.checks.size)
        assertTrue(summary.scorePercent in 0..100)
        assertTrue(summary.safeCount in 0..summary.totalCount)
    }

    @Test
    fun safetyCardExporter_rendersExpectedDimensionsBitmap() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = SafetyCardExporter.renderSafetyCardBitmap(
            context = context,
            auditSummary = null,
            completedChecklistCount = 3,
            totalChecklistCount = 6,
        )
        assertEquals(1080, bitmap.width)
        assertEquals(1350, bitmap.height)
        assertEquals(Bitmap.Config.ARGB_8888, bitmap.config)
        bitmap.recycle()
    }

    @Test
    fun preferencesRepository_persistsAndClearsLocalData() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PreferencesRepository(context)
        repo.clearAllData()

        repo.addLinkScanHistory(
            LinkScanHistoryItem(
                id = "test_1",
                text = "http://wa-verify.xyz/otp",
                preview = "http://wa-verify.xyz/otp",
                riskScore = 80,
                riskLevel = RiskLevel.High,
                timestampLabel = "10:00 AM",
            )
        )
        repo.saveQuizScore(4)
        repo.recordRestartToday(System.currentTimeMillis())

        val stored = repo.preferencesFlow.first()
        assertEquals(1, stored.recentLinkScans.size)
        assertEquals(1, stored.linksAnalyzedCount)
        assertEquals(4, stored.bestQuizScore)
        assertEquals(1, stored.restartStreakCount)

        repo.clearAllData()
        val cleared = repo.preferencesFlow.first()
        assertTrue(cleared.recentLinkScans.isEmpty())
        assertEquals(0, cleared.linksAnalyzedCount)
        assertEquals(0, cleared.bestQuizScore)
        assertEquals(0, cleared.restartStreakCount)
    }

    @Test
    fun reportQuizAndPhishingScenarios_areValid() {
        PegasusReportData.quizQuestions.forEach { q ->
            assertTrue(q.options.size >= 2)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
        }
        SecurityContentData.phishingScenarios.forEach { s ->
            assertTrue(s.messageBody.isNotBlank())
            assertTrue(s.explanation.isNotBlank())
            if (s.isPhishing) {
                assertTrue("Phishing scenario ${s.id} should explain red flags", s.redFlags.isNotEmpty())
            }
        }
    }
}
