package com.example.data

import androidx.compose.runtime.Immutable

enum class NetworkMonitorScenario(val label: String) {
    Balanced("মিশ্র"),
    NormalOnly("স্বাভাবিক"),
    BeaconAnomaly("বিকন অ্যাটাক"),
}

enum class NetworkConnectionStatus(val label: String) {
    Normal("নিরাপদ"),
    Suspicious("সন্দেহজনক"),
    Flagged("উচ্চ ঝুঁকি"),
    SimulatedBlocked("ব্লক করা"),
}

@Immutable
data class NetworkConnectionEvent(
    val id: String,
    val appName: String,
    val packageName: String,
    val endpoint: String,
    val port: Int,
    val protocol: String,
    val bytesTransferredKb: Int,
    val latencyMs: Int,
    val status: NetworkConnectionStatus,
    val riskScore: Int,
    val anomalyReasons: List<String>,
    val timestampLabel: String,
    val isBackground: Boolean,
)

@Immutable
data class TrafficSamplePoint(
    val kbPerSec: Float,
    val isAnomaly: Boolean,
)

@Immutable
data class NetworkMonitorState(
    val isRunning: Boolean = false,
    val scenario: NetworkMonitorScenario = NetworkMonitorScenario.Balanced,
    val events: List<NetworkConnectionEvent> = emptyList(),
    val trafficSamples: List<TrafficSamplePoint> = emptyList(),
    val totalInspected: Int = 0,
    val suspiciousCount: Int = 0,
    val flaggedCount: Int = 0,
    val blockedIds: Set<String> = emptySet(),
    val filterSuspiciousOnly: Boolean = false,
    val expandedEventId: String? = null,
    val latestAlertBanner: String? = null,
)
