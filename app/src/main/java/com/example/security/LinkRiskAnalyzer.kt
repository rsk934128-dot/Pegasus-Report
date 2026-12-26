package com.example.security

import com.example.data.LinkRiskFinding
import com.example.data.LinkRiskReport
import com.example.data.RiskLevel
import java.net.URI

/**
 * 100% offline heuristic risk analyzer for suspicious URLs and SMS messages.
 * Never makes network calls or opens submitted links.
 */
object LinkRiskAnalyzer {

    private val urlRegex = Regex("""(?i)\b(?:https?://|www\.)[^\s<>"]+""")
    private val ipHostRegex = Regex("""^\d{1,3}(?:\.\d{1,3}){3}$""")

    private val shortenerDomains = setOf(
        "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd", "buff.ly",
        "rb.gy", "cutt.ly", "shorturl.at", "rebrand.ly", "tiny.cc",
    )

    private val riskyTlds = setOf(
        "xyz", "top", "click", "tk", "ml", "ga", "cf", "gq", "zip", "mov",
        "icu", "rest", "work", "support", "buzz", "sbs",
    )

    private val urgencyKeywords = listOf(
        "urgent", "immediately", "suspended", "blocked", "verify now", "account locked",
        "otp", "pin", "password", "winner", "prize", "claim now", "confirm identity",
        "জরুরি", "অ্যাকাউন্ট বন্ধ", "স্থগিত", "তাৎক্ষণিক", "যাচাই করুন", "পিন",
        "ওটিপি", "পাসওয়ার্ড", "পুরস্কার", "লটারি", "এখনই ক্লিক", "২৪ ঘণ্টার মধ্যে",
        "বিকাশ", "নগদ",
    )

    private val impersonationTerms = listOf(
        "whatsapp", "wa-", "facebook", "meta", "google", "apple", "imessage",
        "icloud", "telegram", "bank", "paypal", "bkash", "nagad", "secure-login",
        "verify-account", "হোয়াটসঅ্যাপ",
    )

    fun analyze(rawInput: String): LinkRiskReport {
        val text = rawInput.trim()
        val lower = text.lowercase()
        val findings = mutableListOf<LinkRiskFinding>()
        val extractedUrls = urlRegex.findAll(text).map { it.value.trimEnd('.', ',', ')', ']') }.distinct().toList()

        // If user pasted a bare domain like wa-verify.xyz/login
        val candidateUrls = if (extractedUrls.isEmpty() && text.contains('.') && !text.contains(' ')) {
            listOf("http://$text")
        } else {
            extractedUrls
        }

        // URL-based inspection
        candidateUrls.forEach { rawUrl ->
            val normalized = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) {
                rawUrl
            } else {
                "http://$rawUrl"
            }

            if (rawUrl.startsWith("http://", ignoreCase = true)) {
                findings += LinkRiskFinding(
                    title = "অসুরক্ষিত HTTP লিংক",
                    detail = "লিংকটি এনক্রিপ্ট করা HTTPS ব্যবহার করছে না: $rawUrl",
                    points = 20,
                )
            }

            if (rawUrl.contains("@")) {
                findings += LinkRiskFinding(
                    title = "'@' চিহ্নযুক্ত বিভ্রান্তিকর লিংক",
                    detail = "আসল গন্তব্য ডোমেইন লুকাতে URL-এ '@' চিহ্ন ব্যবহার করা হয়েছে।",
                    points = 30,
                )
            }

            val host = runCatching { URI(normalized).host?.lowercase() }.getOrNull().orEmpty()
            if (host.isNotEmpty()) {
                if (ipHostRegex.matches(host)) {
                    findings += LinkRiskFinding(
                        title = "সরাসরি IP ঠিকানা ব্যবহৃত",
                        detail = "বৈধ প্রতিষ্ঠানের নামের বদলে সরাসরি IP ($host) ব্যবহার করা হয়েছে।",
                        points = 35,
                    )
                }

                if (host.contains("xn--")) {
                    findings += LinkRiskFinding(
                        title = "পুনিকোড / ছদ্মবেশী ডোমেইন",
                        detail = "পরিচিত ওয়েবসাইটের মতো দেখতে বিশেষ অক্ষর (xn--) ব্যবহার করা হয়েছে।",
                        points = 35,
                    )
                }

                val matchedShortener = shortenerDomains.firstOrNull { host == it || host.endsWith(".$it") }
                if (matchedShortener != null) {
                    findings += LinkRiskFinding(
                        title = "সংক্ষিপ্ত লিংক (URL Shortener)",
                        detail = "$matchedShortener ব্যবহার করে আসল ওয়েবসাইটের ঠিকানা আড়াল করা হয়েছে।",
                        points = 25,
                    )
                }

                val tld = host.substringAfterLast('.', "")
                if (tld in riskyTlds) {
                    findings += LinkRiskFinding(
                        title = "ঝুঁকিপূর্ণ ডোমেইন এক্সটেনশন (.$tld)",
                        detail = "ফিশিং ও ক্ষতিকর প্রচারণায় .$tld ডোমেইন প্রায়ই ব্যবহৃত হয়।",
                        points = 25,
                    )
                }

                val dotCount = host.count { it == '.' }
                if (dotCount >= 3 && !ipHostRegex.matches(host)) {
                    findings += LinkRiskFinding(
                        title = "অতিরিক্ত সাবডোমেইন",
                        detail = "ডোমেইনটি ($host) অস্বাভাবিকভাবে দীর্ঘ ও জটিল।",
                        points = 15,
                    )
                }

                if (impersonationTerms.any { host.contains(it) }) {
                    val isObviouslyOfficial = host == "whatsapp.com" || host.endsWith(".whatsapp.com") ||
                        host == "google.com" || host.endsWith(".google.com") ||
                        host == "apple.com" || host.endsWith(".apple.com") ||
                        host == "facebook.com" || host.endsWith(".facebook.com") ||
                        host == "meta.com" || host.endsWith(".meta.com")
                    if (!isObviouslyOfficial) {
                        findings += LinkRiskFinding(
                            title = "পরিচিত ব্র্যান্ডের ছদ্মবেশের আশঙ্কা",
                            detail = "ডোমেইনে জনপ্রিয় সেবার নাম থাকলেও এটি অফিশিয়াল ঠিকানা নাও হতে পারে ($host)।",
                            points = 25,
                        )
                    }
                }
            }
        }

        // Social engineering / urgency keywords in message text
        val matchedUrgency = urgencyKeywords.filter { lower.contains(it.lowercase()) }.distinct()
        if (matchedUrgency.isNotEmpty()) {
            val preview = matchedUrgency.take(4).joinToString(", ")
            val points = (matchedUrgency.size * 12).coerceAtMost(35)
            findings += LinkRiskFinding(
                title = "চাপ সৃষ্টিকারী বা সংবেদনশীল শব্দ শনাক্ত",
                detail = "বার্তায় সন্দেহজনক শব্দ পাওয়া গেছে: $preview",
                points = points,
            )
        }

        if (candidateUrls.isNotEmpty() && matchedUrgency.isNotEmpty()) {
            findings += LinkRiskFinding(
                title = "লিংক ও জরুরি চাপের সমন্বয়",
                detail = "জরুরি বার্তার সাথে বহিরাগত লিংক থাকা স্পিয়ার ফিশিংয়ের অন্যতম প্রধান লক্ষণ।",
                points = 15,
            )
        }

        // Deduplicate by title and cap at 100
        val distinctFindings = findings.distinctBy { it.title }
        val score = distinctFindings.sumOf { it.points }.coerceIn(0, 100)
        val level = when {
            score >= 60 -> RiskLevel.High
            score >= 25 -> RiskLevel.Medium
            else -> RiskLevel.Low
        }

        val recommendation = when (level) {
            RiskLevel.High -> "এই লিংকে ক্লিক করবেন না এবং কোনো ওটিপি বা পিন দেবেন না। প্রেরককে ব্লক করুন ও বার্তাটি মুছে ফেলুন।"
            RiskLevel.Medium -> "সতর্ক থাকুন। লিংকটি সরাসরি না খুলে সংশ্লিষ্ট প্রতিষ্ঠানের অফিশিয়াল অ্যাপ বা ওয়েবসাইটে গিয়ে তথ্য যাচাই করুন।"
            RiskLevel.Low -> "বড় কোনো ফিশিং সূচক পাওয়া যায়নি। তবে অজানা প্রেরকের ফাইল বা লিংকের ব্যাপারে সবসময় সতর্ক থাকুন।"
        }

        return LinkRiskReport(
            inputPreview = if (text.length > 90) text.take(90) + "…" else text,
            riskScore = score,
            riskLevel = level,
            findings = distinctFindings,
            recommendation = recommendation,
            checkedUrls = candidateUrls,
        )
    }
}
