package com.example.security

import com.example.data.NetworkConnectionEvent
import com.example.data.NetworkConnectionStatus
import com.example.data.NetworkMonitorScenario
import com.example.data.TrafficSamplePoint
import java.util.Locale
import kotlin.random.Random

object NetworkConnectionSimulator {

    private data class EndpointTemplate(
        val appName: String,
        val packageName: String,
        val endpoint: String,
        val port: Int,
        val protocol: String,
        val minKb: Int,
        val maxKb: Int,
        val isBackground: Boolean,
        val isPeriodicBurst: Boolean = false,
    )

    // RFC-5737 documentation IP ranges and .example synthetic domains only
    private val normalTemplates = listOf(
        EndpointTemplate("সিস্টেম আপডেট", "com.android.updater", "updates.android.example", 443, "TLS 1.3", 28, 180, true),
        EndpointTemplate("ব্রাউজার", "org.browser.safe", "cdn.news-portal.example", 443, "HTTPS", 42, 320, false),
        EndpointTemplate("মেসেজিং", "com.chat.client", "push.messaging.example", 443, "TLS 1.3", 12, 95, true),
        EndpointTemplate("ম্যাপস", "com.maps.nav", "tiles.maps.example", 443, "HTTPS", 65, 290, false),
        EndpointTemplate("সময় সিঙ্ক", "android.time", "ntp.time.example", 123, "NTP", 2, 12, true),
        EndpointTemplate("ক্লাউড ড্রাইভ", "com.cloud.docs", "sync.storage.example", 443, "TLS 1.3", 85, 420, true),
        EndpointTemplate("মিডিয়া প্লেয়ার", "com.audio.stream", "edge.audio.example", 443, "HTTPS", 120, 480, false),
    )

    private val suspiciousTemplates = listOf(
        EndpointTemplate("অজানা ব্যাকগ্রাউন্ড সেবা", "com.sys.helper.svc", "198.51.100.42", 4444, "TCP", 640, 1850, true, isPeriodicBurst = true),
        EndpointTemplate("সিঙ্ক এজেন্ট", "com.sync.agent.opt", "cdn-telemetry-sync.xyz", 8443, "TLS 1.2", 420, 1480, true, isPeriodicBurst = true),
        EndpointTemplate("ক্লিপবোর্ড ইউটিলিটি", "com.tools.clipper", "203.0.113.77", 8080, "HTTP", 280, 960, true, isPeriodicBurst = false),
        EndpointTemplate("মিডিয়া সার্ভিস", "com.media.cache.bg", "xn--backup-cl0ud.icu", 443, "HTTPS", 950, 2100, true, isPeriodicBurst = true),
        EndpointTemplate("নোটিফিকেশন ব্রিজ", "com.push.bridge.x", "192.0.2.155", 5555, "TCP", 510, 1320, true, isPeriodicBurst = true),
        EndpointTemplate("ফটো অপ্টিমাইজার", "com.photo.boost", "upload-cloud-check.top", 9001, "HTTP", 780, 1950, true, isPeriodicBurst = false),
    )

    private val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
    private val suspiciousTlds = listOf(".xyz", ".top", ".icu", ".click", ".buzz", ".rest", ".gq", ".tk", ".zip")
    private val unusualPorts = setOf(4444, 5555, 6667, 1337, 9001, 8080, 8443, 31337)
    private val suspiciousKeywords = listOf("telemetry", "cdn-sync", "wa-verify", "upload-cloud", "update-agent", "track", "beacon")

    data class EndpointAnalysis(
        val riskScore: Int,
        val status: NetworkConnectionStatus,
        val anomalyReasons: List<String>,
    )

    fun analyzeEndpoint(
        endpoint: String,
        port: Int,
        protocol: String,
        bytesTransferredKb: Int,
        isBackground: Boolean,
        isPeriodicBurst: Boolean = false,
    ): EndpointAnalysis {
        val normalizedHost = endpoint.trim().lowercase(Locale.ROOT)
        val normalizedProtocol = protocol.trim().uppercase(Locale.ROOT)
        val reasons = mutableListOf<String>()
        var score = 0

        if (ipv4Regex.matches(normalizedHost)) {
            score += 35
            reasons.add("ডোমেইনের বদলে সরাসরি IP ঠিকানায় ($normalizedHost) সংযোগ।")
        }

        if (normalizedHost.contains("xn--")) {
            score += 30
            reasons.add("পুনিকোড (xn--) ছদ্মবেশী ডোমেইন নাম শনাক্ত হয়েছে।")
        }

        val matchedTld = suspiciousTlds.firstOrNull { normalizedHost.endsWith(it) }
        if (matchedTld != null) {
            score += 25
            reasons.add("অল্প ব্যবহৃত বা ঝুঁকিপূর্ণ ডোমেইন এক্সটেনশন ($matchedTld)।")
        }

        if (port in unusualPorts) {
            score += 25
            reasons.add("অস্বাভাবিক আউটবাউন্ড পোর্ট ($port) ব্যবহৃত হচ্ছে।")
        }

        if (normalizedProtocol == "HTTP" || normalizedProtocol == "TCP") {
            score += 20
            reasons.add("এনক্রিপশনবিহীন প্রোটোকল ($normalizedProtocol) দিয়ে তথ্য পাঠানো হচ্ছে।")
        }

        if (suspiciousKeywords.any { normalizedHost.contains(it) } && (matchedTld != null || ipv4Regex.matches(normalizedHost) || port in unusualPorts)) {
            score += 15
            reasons.add("ছদ্মবেশী টেলিমেট্রি বা ব্যাকআপ নামকরণের ধাঁচ।")
        }

        if (isBackground && bytesTransferredKb >= 1100) {
            score += 20
            reasons.add("ব্যাকগ্রাউন্ডে অস্বাভাবিক পরিমাণ ডেটা ($bytesTransferredKb KB) আপলোড।")
        }

        if (isPeriodicBurst) {
            score += 25
            reasons.add("নির্দিষ্ট বিরতিতে পুনরাবৃত্ত বিকন সিগন্যালের (Beacon burst) আচরণ।")
        }

        val finalScore = score.coerceIn(0, 100)
        val status = when {
            finalScore >= 60 -> NetworkConnectionStatus.Flagged
            finalScore >= 30 -> NetworkConnectionStatus.Suspicious
            else -> NetworkConnectionStatus.Normal
        }
        return EndpointAnalysis(
            riskScore = finalScore,
            status = status,
            anomalyReasons = reasons,
        )
    }

    fun generateSampleEvent(
        scenario: NetworkMonitorScenario,
        tickIndex: Int,
        timestampLabel: String,
        random: Random = Random.Default,
    ): NetworkConnectionEvent {
        val pickSuspicious = when (scenario) {
            NetworkMonitorScenario.NormalOnly -> false
            NetworkMonitorScenario.BeaconAnomaly -> tickIndex % 2 == 0 || random.nextFloat() < 0.72f
            NetworkMonitorScenario.Balanced -> tickIndex % 4 == 2 || random.nextFloat() < 0.28f
        }
        val pool = if (pickSuspicious) suspiciousTemplates else normalTemplates
        val template = pool[random.nextInt(pool.size)]
        val bytesKb = random.nextInt(template.minKb, template.maxKb + 1)
        val latency = if (pickSuspicious) random.nextInt(140, 480) else random.nextInt(18, 95)

        val analysis = analyzeEndpoint(
            endpoint = template.endpoint,
            port = template.port,
            protocol = template.protocol,
            bytesTransferredKb = bytesKb,
            isBackground = template.isBackground,
            isPeriodicBurst = template.isPeriodicBurst,
        )

        return NetworkConnectionEvent(
            id = "net_${tickIndex}_${random.nextInt(1000, 9999)}",
            appName = template.appName,
            packageName = template.packageName,
            endpoint = template.endpoint,
            port = template.port,
            protocol = template.protocol,
            bytesTransferredKb = bytesKb,
            latencyMs = latency,
            status = analysis.status,
            riskScore = analysis.riskScore,
            anomalyReasons = analysis.anomalyReasons,
            timestampLabel = timestampLabel,
            isBackground = template.isBackground,
        )
    }

    fun injectAnomalyEvent(
        tickIndex: Int,
        timestampLabel: String,
        random: Random = Random.Default,
    ): NetworkConnectionEvent {
        val template = suspiciousTemplates[0]
        val bytesKb = random.nextInt(1350, 2400)
        val analysis = analyzeEndpoint(
            endpoint = template.endpoint,
            port = template.port,
            protocol = template.protocol,
            bytesTransferredKb = bytesKb,
            isBackground = true,
            isPeriodicBurst = true,
        )
        return NetworkConnectionEvent(
            id = "net_inj_${tickIndex}_${random.nextInt(1000, 9999)}",
            appName = template.appName,
            packageName = template.packageName,
            endpoint = template.endpoint,
            port = template.port,
            protocol = template.protocol,
            bytesTransferredKb = bytesKb,
            latencyMs = random.nextInt(210, 420),
            status = analysis.status,
            riskScore = analysis.riskScore,
            anomalyReasons = analysis.anomalyReasons,
            timestampLabel = timestampLabel,
            isBackground = true,
        )
    }

    fun toTrafficSample(event: NetworkConnectionEvent): TrafficSamplePoint {
        return TrafficSamplePoint(
            kbPerSec = event.bytesTransferredKb.toFloat(),
            isAnomaly = event.status == NetworkConnectionStatus.Suspicious ||
                event.status == NetworkConnectionStatus.Flagged,
        )
    }

    fun seedInitialSamples(): List<TrafficSamplePoint> = listOf(
        TrafficSamplePoint(45f, false),
        TrafficSamplePoint(72f, false),
        TrafficSamplePoint(58f, false),
        TrafficSamplePoint(95f, false),
        TrafficSamplePoint(64f, false),
        TrafficSamplePoint(110f, false),
        TrafficSamplePoint(82f, false),
        TrafficSamplePoint(54f, false),
    )
}
