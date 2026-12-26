package com.example

import com.example.data.NetworkConnectionStatus
import com.example.data.NetworkMonitorScenario
import com.example.security.NetworkConnectionSimulator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class NetworkMonitorTest {

    @Test
    fun analyzeEndpoint_normalHttpsDomain_returnsNormal() {
        val result = NetworkConnectionSimulator.analyzeEndpoint(
            endpoint = "updates.android.example",
            port = 443,
            protocol = "TLS 1.3",
            bytesTransferredKb = 120,
            isBackground = true,
            isPeriodicBurst = false,
        )
        assertEquals(NetworkConnectionStatus.Normal, result.status)
        assertEquals(0, result.riskScore)
        assertTrue(result.anomalyReasons.isEmpty())
    }

    @Test
    fun analyzeEndpoint_rawIpOddPortTcpBeacon_returnsFlaggedWithReasons() {
        val result = NetworkConnectionSimulator.analyzeEndpoint(
            endpoint = "198.51.100.42",
            port = 4444,
            protocol = "TCP",
            bytesTransferredKb = 1450,
            isBackground = true,
            isPeriodicBurst = true,
        )
        assertEquals(NetworkConnectionStatus.Flagged, result.status)
        assertTrue("Expected high risk score, got ${result.riskScore}", result.riskScore >= 80)
        assertTrue(result.anomalyReasons.size >= 4)
    }

    @Test
    fun analyzeEndpoint_punycodeSuspiciousTldLargeUpload_returnsFlagged() {
        val result = NetworkConnectionSimulator.analyzeEndpoint(
            endpoint = "xn--backup-cl0ud.icu",
            port = 443,
            protocol = "HTTPS",
            bytesTransferredKb = 1600,
            isBackground = true,
            isPeriodicBurst = false,
        )
        assertEquals(NetworkConnectionStatus.Flagged, result.status)
        assertTrue(result.anomalyReasons.any { it.contains("xn--") })
        assertTrue(result.anomalyReasons.any { it.contains(".icu") })
    }

    @Test
    fun generateSampleEvent_normalScenarioAlwaysProducesNormal() {
        val random = Random(42)
        repeat(10) { tick ->
            val event = NetworkConnectionSimulator.generateSampleEvent(
                scenario = NetworkMonitorScenario.NormalOnly,
                tickIndex = tick,
                timestampLabel = "10:00:00 AM",
                random = random,
            )
            assertEquals(NetworkConnectionStatus.Normal, event.status)
            assertTrue(event.endpoint.endsWith(".example"))
        }
    }

    @Test
    fun injectAnomalyEvent_alwaysProducesFlaggedSyntheticAlert() {
        val event = NetworkConnectionSimulator.injectAnomalyEvent(
            tickIndex = 7,
            timestampLabel = "10:05:12 AM",
            random = Random(99),
        )
        assertEquals(NetworkConnectionStatus.Flagged, event.status)
        assertTrue(event.isBackground)
        assertTrue(event.anomalyReasons.isNotEmpty())
        assertTrue(event.endpoint.startsWith("198.51.100."))
    }
}
