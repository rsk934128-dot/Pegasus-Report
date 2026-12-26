package com.example.data

import androidx.compose.runtime.Immutable

enum class SegmentRisk {
    Safe,
    Warning,
    Danger,
}

@Immutable
data class UrlSegmentExplanation(
    val token: String,
    val label: String,
    val explanation: String,
    val risk: SegmentRisk,
)

@Immutable
data class UrlAnatomyExample(
    val id: String,
    val tabLabel: String,
    val title: String,
    val fullUrl: String,
    val expectedLevel: RiskLevel,
    val summary: String,
    val segments: List<UrlSegmentExplanation>,
)

@Immutable
data class TransparencyItem(
    val id: String,
    val title: String,
    val isRealDeviceTool: Boolean,
    val detail: String,
)

@Immutable
data class ResearchSourceItem(
    val id: String,
    val organization: String,
    val title: String,
    val summary: String,
    val url: String,
)

object EducationalLabData {

    val urlAnatomyExamples = listOf(
        UrlAnatomyExample(
            id = "ex_safe",
            tabLabel = "নিরাপদ উদাহরণ",
            title = "অফিশিয়াল HTTPS নিরাপত্তা পাতা",
            fullUrl = "https://www.whatsapp.com/security",
            expectedLevel = RiskLevel.Low,
            summary = "এনক্রিপ্টেড সংযোগ, পরিচিত মূল ডোমেইন এবং কোনো গোপন কোড বা জরুরি চাপ নেই।",
            segments = listOf(
                UrlSegmentExplanation(
                    token = "https://",
                    label = "এনক্রিপ্টেড প্রোটোকল",
                    explanation = "তথ্য পরিবহনের সময় এনক্রিপ্টেড থাকে, তবে শুধু HTTPS থাকলেই সাইট নিরাপদ নিশ্চিত হয় না।",
                    risk = SegmentRisk.Safe,
                ),
                UrlSegmentExplanation(
                    token = "www.whatsapp.com",
                    label = "প্রকৃত মূল ডোমেইন",
                    explanation = "অফিশিয়াল প্রতিষ্ঠানের সঠিক বানানযুক্ত ডোমেইন—কোনো অতিরিক্ত হাইফেন বা ভুয়া শব্দ নেই।",
                    risk = SegmentRisk.Safe,
                ),
                UrlSegmentExplanation(
                    token = "/security",
                    label = "স্বাভাবিক পাথ",
                    explanation = "সাধারণ তথ্যমূলক পাতা; এখানে পিন, ওটিপি বা লগইন ফর্ম চাওয়া হয়নি।",
                    risk = SegmentRisk.Safe,
                ),
            ),
        ),
        UrlAnatomyExample(
            id = "ex_phish",
            tabLabel = "ফিশিং উদাহরণ",
            title = "ভুয়া যাচাইকরণ লিংক (স্পিয়ার ফিশিং)",
            fullUrl = "http://wa-verify-alert.xyz/otp",
            expectedLevel = RiskLevel.High,
            summary = "অপরিচিত এক্সটেনশন ও নকল ব্র্যান্ড নাম দিয়ে ভয় দেখিয়ে ওটিপি চুরির চেষ্টা।",
            segments = listOf(
                UrlSegmentExplanation(
                    token = "http://",
                    label = "অসুরক্ষিত সংযোগ",
                    explanation = "এনক্রিপশনবিহীন লিংক—আধুনিক ব্যাংক বা মেসেজিং সেবা কখনো HTTP লিংকে যাচাই করে না।",
                    risk = SegmentRisk.Danger,
                ),
                UrlSegmentExplanation(
                    token = "wa-verify-alert",
                    label = "ছদ্মবেশী নাম",
                    explanation = "আসল নামের সাথে 'verify' বা 'alert' যুক্ত করে বিভ্রান্তি তৈরি করা হয়েছে।",
                    risk = SegmentRisk.Warning,
                ),
                UrlSegmentExplanation(
                    token = ".xyz",
                    label = "ঝুঁকিপূর্ণ এক্সটেনশন",
                    explanation = "ফিশিং ক্যাম্পেইনে প্রায়ই সস্তা ও অপ্রচলিত .xyz বা .top ডোমেইন ব্যবহৃত হয়।",
                    risk = SegmentRisk.Danger,
                ),
                UrlSegmentExplanation(
                    token = "/otp",
                    label = "সংবেদনশীল লক্ষ্য",
                    explanation = "ওটিপি বা অ্যাকাউন্ট তথ্য হাতিয়ে নেওয়ার জন্য তৈরি ভুয়া ফর্মের ইঙ্গিত।",
                    risk = SegmentRisk.Danger,
                ),
            ),
        ),
        UrlAnatomyExample(
            id = "ex_punycode",
            tabLabel = "ছদ্মবেশী কৌশল",
            title = "‘@’ বিভ্রান্তি ও পুনিকোড (xn--) আক্রমণ",
            fullUrl = "https://safe.example@xn--icloud-login.icu/reset",
            expectedLevel = RiskLevel.High,
            summary = "‘@’ চিহ্নের আগের অংশ ব্রাউজার উপেক্ষা করে; আসল গন্তব্য ডান পাশের পুনিকোড ডোমেইন।",
            segments = listOf(
                UrlSegmentExplanation(
                    token = "safe.example@",
                    label = "চোখ ধাঁধানো অংশ",
                    explanation = "ব্রাউজার ‘@’ চিহ্নের বাম পাশের অংশকে ইউজারনেম মনে করে—এটি আসল ওয়েবসাইট নয়!",
                    risk = SegmentRisk.Danger,
                ),
                UrlSegmentExplanation(
                    token = "xn--icloud-login",
                    label = "পুনিকোড ডোমেইন",
                    explanation = "ভিন্ন বর্ণমালার অক্ষর দিয়ে পরিচিত নামের মতো দেখতে নকল ডোমেইন বানানো হয়েছে।",
                    risk = SegmentRisk.Danger,
                ),
                UrlSegmentExplanation(
                    token = ".icu",
                    label = "অপ্রচলিত এক্সটেনশন",
                    explanation = "পরিচিত টেক প্রতিষ্ঠানের পরিবর্তে সন্দেহজনক ডোমেইন এক্সটেনশন ব্যবহার করা হয়েছে।",
                    risk = SegmentRisk.Warning,
                ),
                UrlSegmentExplanation(
                    token = "/reset",
                    label = "পাসওয়ার্ড ফাঁদ",
                    explanation = "অ্যাকাউন্ট রিসেটের ভান করে বর্তমান পাসওয়ার্ড সংগ্রহের কৌশল।",
                    risk = SegmentRisk.Warning,
                ),
            ),
        ),
    )

    val transparencyMatrix = listOf(
        TransparencyItem(
            id = "tr_audit",
            title = "ডিভাইস নিরাপত্তা যাচাই ও আপটাইম",
            isRealDeviceTool = true,
            detail = "অ্যান্ড্রয়েডের উন্মুক্ত সিস্টেম সেটিংস (OS, প্যাচ, স্ক্রিন লক, ডেভেলপার অপশন) ও প্রকৃত আপটাইম পড়ে।",
        ),
        TransparencyItem(
            id = "tr_perm",
            title = "অ্যাপ পারমিশন নিরীক্ষা",
            isRealDeviceTool = true,
            detail = "PackageManager দিয়ে আপনার ফোনে ক্যামেরা, মাইক ও লোকেশন অনুমতিপ্রাপ্ত অ্যাপের তালিকা দেখায়।",
        ),
        TransparencyItem(
            id = "tr_link",
            title = "অফলাইন লিংক পরীক্ষক ও ডিভাইস লক",
            isRealDeviceTool = true,
            detail = "কোনো সার্ভারে তথ্য না পাঠিয়েই ফোনে হিউরিস্টিক নিয়ম চালিয়ে লিংক যাচাই করে; হিস্ট্রি ফোনের লকে সুরক্ষিত থাকে।",
        ),
        TransparencyItem(
            id = "tr_lab",
            title = "নেটওয়ার্ক অ্যানোমালি ল্যাব ও আক্রমণ ডেমো",
            isRealDeviceTool = false,
            detail = "অ্যান্ড্রয়েড সাধারণ অ্যাপকে প্যাকেট পর্যবেক্ষণের অনুমতি দেয় না। তাই এখানে কেবল শিক্ষামূলক কৃত্রিম উদাহরণ (.example ও RFC-5737) দেখানো হয়।",
        ),
    )

    val verifiedResearchSources = listOf(
        ResearchSourceItem(
            id = "src_amnesty",
            organization = "Amnesty International",
            title = "Amnesty Tech Security Lab",
            summary = "পেগাসাসের ফরেনসিক গবেষণা, সূচক (IoC) এবং স্পাইওয়্যার শনাক্তকরণ পদ্ধতি।",
            url = "https://securitylab.amnesty.org/",
        ),
        ResearchSourceItem(
            id = "src_citizen",
            organization = "University of Toronto",
            title = "The Citizen Lab",
            summary = "সাংবাদিক ও মানবাধিকার কর্মীদের ওপর নজরদারি স্পাইওয়্যার নিয়ে আন্তর্জাতিক তদন্ত।",
            url = "https://citizenlab.ca/",
        ),
        ResearchSourceItem(
            id = "src_project_zero",
            organization = "Google",
            title = "Google Project Zero",
            summary = "জিরো-ক্লিক দুর্বলতা ও আধুনিক মোবাইল নিরাপত্তা গবেষণার কারিগরি প্রতিবেদন।",
            url = "https://googleprojectzero.blogspot.com/",
        ),
        ResearchSourceItem(
            id = "src_bis",
            organization = "U.S. Dept. of Commerce",
            title = "BIS Entity List (NSO Group)",
            summary = "২০২১ সালে এনএসও গ্রুপকে যুক্তরাষ্ট্রের বাণিজ্য নিষেধাজ্ঞার তালিকায় যুক্ত করার ঘোষণা।",
            url = "https://www.bis.gov/",
        ),
    )
}
