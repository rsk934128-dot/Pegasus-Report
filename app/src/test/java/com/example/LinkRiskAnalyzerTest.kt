package com.example

import com.example.data.RiskLevel
import com.example.security.LinkRiskAnalyzer
import com.example.security.UptimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class LinkRiskAnalyzerTest {

    @Test
    fun phishingSmsWithHttpAndXyzAndBengaliUrgency_returnsHighRisk() {
        val report = LinkRiskAnalyzer.analyze(
            "জরুরি নোটিশ! আপনার হোয়াটসঅ্যাপ অ্যাকাউন্ট বন্ধ হবে। যাচাই করুন http://wa-verify.xyz/otp"
        )
        assertEquals(RiskLevel.High, report.riskLevel)
        assertTrue("Expected score >= 60 but was ${report.riskScore}", report.riskScore >= 60)
        assertTrue(report.findings.isNotEmpty())
    }

    @Test
    fun ipAddressAndAtObfuscation_flaggedAsHighRisk() {
        val report = LinkRiskAnalyzer.analyze(
            "Confirm identity immediately: http://198.51.100.42/login@bank"
        )
        assertEquals(RiskLevel.High, report.riskLevel)
        assertTrue(report.findings.any { it.title.contains("IP") })
        assertTrue(report.findings.any { it.title.contains("@") })
    }

    @Test
    fun punycodeAndShortener_detected() {
        val puny = LinkRiskAnalyzer.analyze("https://xn--whatsapp-9ya.com/verify")
        assertTrue(puny.findings.any { it.title.contains("পুনিকোড") || it.title.contains("ছদ্মবেশী") })

        val shortener = LinkRiskAnalyzer.analyze("Check file now: https://bit.ly/3xK9pLm")
        assertTrue(shortener.findings.any { it.title.contains("সংক্ষিপ্ত") })
    }

    @Test
    fun normalBengaliMessage_returnsLowRiskZeroScore() {
        val report = LinkRiskAnalyzer.analyze(
            "বৈঠকের জন্য আগামীকাল সকাল ১০টায় অফিসে দেখা হবে। কোনো লিংক নেই।"
        )
        assertEquals(RiskLevel.Low, report.riskLevel)
        assertEquals(0, report.riskScore)
        assertTrue(report.findings.isEmpty())
    }

    @Test
    fun officialWhatsappHttpsUrl_notFlaggedAsBrandImpersonation() {
        val report = LinkRiskAnalyzer.analyze("https://www.whatsapp.com/security")
        assertEquals(RiskLevel.Low, report.riskLevel)
        assertTrue(report.findings.none { it.title.contains("ছদ্মবেশ") })
    }

    @Test
    fun bareSuspiciousDomain_analyzedWithoutScheme() {
        val report = LinkRiskAnalyzer.analyze("wa-check.top/otp")
        assertTrue("Expected score >= 25 but was ${report.riskScore}", report.riskScore >= 25)
    }

    @Test
    fun uptimeFormatter_formatsMinutesHoursAndDaysInBengali() {
        assertEquals("৪৫ মিনিট", UptimeFormatter.formatBengali(TimeUnit.MINUTES.toMillis(45)))
        assertEquals(
            "৩ ঘণ্টা ১৫ মিনিট",
            UptimeFormatter.formatBengali(TimeUnit.HOURS.toMillis(3) + TimeUnit.MINUTES.toMillis(15)),
        )
        assertEquals(
            "২ দিন ৫ ঘণ্টা",
            UptimeFormatter.formatBengali(TimeUnit.DAYS.toMillis(2) + TimeUnit.HOURS.toMillis(5)),
        )
    }
}
