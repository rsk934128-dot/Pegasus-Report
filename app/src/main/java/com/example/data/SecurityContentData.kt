package com.example.data

object SecurityContentData {

    val emergencySteps = listOf(
        EmergencyStep(
            id = "em_disconnect",
            phaseLabel = "ধাপ ১ • তাৎক্ষণিক",
            title = "নেটওয়ার্ক ও ইন্টারনেট বিচ্ছিন্ন করুন",
            description = "সন্দেহজনক আচরণ বা অজানা সংকেত লক্ষ্য করলে প্রথমে ফোনে Airplane Mode চালু করুন অথবা Wi-Fi ও মোবাইল ডেটা বন্ধ করুন।",
            tip = "এতে দূরবর্তী সার্ভারে তাৎক্ষণিক তথ্য পাঠানো বা নতুন পেলোড ডাউনলোড ব্যাহত হয়।",
        ),
        EmergencyStep(
            id = "em_restart",
            phaseLabel = "ধাপ ২ • মেমোরি পরিষ্কার",
            title = "ডিভাইস সম্পূর্ণ বন্ধ করে পুনরায় চালু করুন",
            description = "ফোনটি Power Off করে ৩০ সেকেন্ড পর আবার চালু করুন। তবে পুনরায় সন্দেহজনক লিংকে ক্লিক করবেন না।",
            tip = "র‍্যাম-ভিত্তিক ম্যালওয়্যারের অস্থায়ী প্রক্রিয়াগুলো রিস্টার্টে অনেক ক্ষেত্রে মুছে যায়।",
        ),
        EmergencyStep(
            id = "em_passwords",
            phaseLabel = "ধাপ ৩ • অ্যাকাউন্ট সুরক্ষা",
            title = "অন্য একটি নিরাপদ ডিভাইস থেকে পাসওয়ার্ড বদলান",
            description = "ইমেইল, মেসেজিং অ্যাপ, ব্যাংকিং ও সোশ্যাল অ্যাকাউন্টের পাসওয়ার্ড পরিবর্তন করুন এবং টু-ফ্যাক্টর অথেনটিকেশন (2FA) সক্রিয় করুন।",
            tip = "সম্ভব হলে SMS OTP-র বদলে Authenticator অ্যাপ বা হার্ডওয়্যার সিকিউরিটি কি ব্যবহার করুন।",
        ),
        EmergencyStep(
            id = "em_update",
            phaseLabel = "ধাপ ৪ • সিস্টেম শক্তিশালীকরণ",
            title = "ওএস ও সব অ্যাপ সর্বশেষ সংস্করণে আপডেট করুন",
            description = "নিরাপদ নেটওয়ার্কে সংযুক্ত হয়ে অ্যান্ড্রয়েড সিকিউরিটি প্যাচ, ব্রাউজার ও মেসেজিং অ্যাপগুলো আপডেট করুন।",
            tip = "অপরিচিত বা অব্যবহৃত অ্যাপগুলো আনইনস্টল করুন এবং ক্যামেরা/মাইকের পারমিশন যাচাই করুন।",
        ),
        EmergencyStep(
            id = "em_evidence",
            phaseLabel = "ধাপ ৫ • প্রমাণ সংরক্ষণ",
            title = "সন্দেহজনক মেসেজ বা কল লগের স্ক্রিনশট রাখুন",
            description = "ফ্যাক্টরি রিসেট করার আগে সন্দেহজনক লিংক, অজানা নম্বর বা অস্বাভাবিক নোটিফিকেশনের বিবরণ লিখে বা ছবি তুলে রাখুন।",
            tip = "কোনো সন্দেহজনক লিংকে আবার ক্লিক করে প্রমাণ দেখতে যাবেন না।",
        ),
        EmergencyStep(
            id = "em_expert",
            phaseLabel = "ধাপ ৬ • পেশাদার সহায়তা",
            title = "ডিজিটাল নিরাপত্তা বিশেষজ্ঞের সাথে যোগাযোগ করুন",
            description = "আপনি যদি সাংবাদিক, মানবাধিকার কর্মী বা উচ্চ-ঝুঁকিপূর্ণ পেশায় থাকেন, তবে প্রতিষ্ঠানের আইটি টিম বা বিশ্বস্ত ডিজিটাল নিরাপত্তা সংস্থার পরামর্শ নিন।",
            tip = "উচ্চ ঝুঁকির ক্ষেত্রে প্রয়োজনে নিরাপদ ব্যাকআপ নিয়ে ফ্যাক্টরি রিসেট বিবেচনা করুন।",
        ),
    )

    val phishingScenarios = listOf(
        PhishingScenario(
            id = "phish_1",
            sender = "+880 17XX-004192",
            channel = "SMS",
            timestampLabel = "আজ • ১০:১২ AM",
            messageBody = "জরুরি নোটিশ! আপনার হোয়াটসঅ্যাপ অ্যাকাউন্ট নিরাপত্তা ঝুঁকির কারণে ২৪ ঘণ্টার মধ্যে বন্ধ হবে। তাৎক্ষণিক যাচাই করতে নিচের লিংকে ক্লিক করুন।",
            previewLink = "http://wa-verify-alert.xyz/unlock",
            isPhishing = true,
            redFlags = listOf(
                "অপরিচিত সাধারণ মোবাইল নম্বর থেকে পাঠানো",
                "ভয় দেখানো ও দ্রুত সময়ের চাপ (২৪ ঘণ্টা)",
                "অসুরক্ষিত http:// ও সন্দেহজনক .xyz ডোমেইন",
                "নকল ব্র্যান্ড নাম (wa-verify-alert)",
            ),
            explanation = "এটি একটি স্পষ্ট স্পিয়ার ফিশিং বার্তা। অফিশিয়াল মেসেজিং প্ল্যাটফর্ম কখনোই অজানা নম্বর বা .xyz লিংকে যাচাইকরণ চায় না।",
        ),
        PhishingScenario(
            id = "phish_2",
            sender = "Google",
            channel = "সিস্টেম সতর্কতা",
            timestampLabel = "গতকাল • ০৮:৪০ PM",
            messageBody = "আপনার ডিভাইসের জন্য নতুন অ্যান্ড্রয়েড নিরাপত্তা আপডেট প্রস্তুত। ইনস্টল করতে সরাসরি ফোনের Settings > System > Software Update অপশনে যান।",
            previewLink = null,
            isPhishing = false,
            redFlags = emptyList(),
            explanation = "এটি নিরাপদ বার্তা। এতে কোনো বহিরাগত লিংক বা গোপন কোড চাওয়া হয়নি এবং সরাসরি ফোনের নিজস্ব Settings মেনু ব্যবহারের পরামর্শ দেওয়া হয়েছে।",
        ),
        PhishingScenario(
            id = "phish_3",
            sender = "Alert-Security",
            channel = "মেসেজিং অ্যাপ",
            timestampLabel = "২ দিন আগে",
            messageBody = "আপনার ছবির একটি জরুরি আর্কাইভ শেয়ার করা হয়েছে। এখনই দেখতে ও লগইন করতে ট্যাপ করুন:",
            previewLink = "https://bit.ly/3xK9pLm-doc",
            isPhishing = true,
            redFlags = listOf(
                "অস্পষ্ট প্রেরকের নাম (Alert-Security)",
                "আসল গন্তব্য আড়াল করতে সংক্ষিপ্ত লিংক (bit.ly)",
                "অপ্রত্যাশিত ফাইল খুলে লগইন করার প্রলোভন",
            ),
            explanation = "পেগাসাসের মতো আক্রমণের প্রাথমিক সংস্করণে এ ধরনের লোভনীয় বা জরুরি লিংক পাঠিয়ে লক্ষ্যবস্তুকে ক্লিক করানো হতো।",
        ),
        PhishingScenario(
            id = "phish_4",
            sender = "Bank-Support",
            channel = "SMS",
            timestampLabel = "৩ দিন আগে",
            messageBody = "প্রিয় গ্রাহক, আপনার অ্যাকাউন্ট সাময়িকভাবে স্থগিত করা হয়েছে। পুনরায় চালু করতে পিন ও ৬ সংখ্যার OTP নিচের ফর্মে জমা দিন।",
            previewLink = "http://198.51.100.42/secure-bank",
            isPhishing = true,
            redFlags = listOf(
                "সরাসরি IP ঠিকানাভিত্তিক সন্দেহজনক লিংক",
                "পিন ও OTP তথ্য চাওয়া হয়েছে",
                "অসুরক্ষিত HTTP সংযোগ",
            ),
            explanation = "কোনো ব্যাংক বা বৈধ প্রতিষ্ঠান কখনোই এসএমএস লিংকের মাধ্যমে পিন বা ওটিপি চায় না। IP অ্যাড্রেসযুক্ত লিংক অত্যন্ত ঝুঁকিপূর্ণ।",
        ),
        PhishingScenario(
            id = "phish_5",
            sender = "অফিস টিম (নাহিদ)",
            channel = "পরিচিত চ্যাট",
            timestampLabel = "আজ • ০২:১৫ PM",
            messageBody = "আগামীকাল সকাল ১১টায় আমাদের নিরাপত্তা কর্মশালার মিটিং। কোনো ফাইল বা লিংক পাঠাচ্ছি না, মিটিংয়ে সরাসরি আলোচনা করব।",
            previewLink = null,
            isPhishing = false,
            redFlags = emptyList(),
            explanation = "এটি স্বাভাবিক ও নিরাপদ বার্তা। পরিচিত প্রেরক, কোনো চাপ সৃষ্টি করা হয়নি এবং কোনো সন্দেহজনক লিংক বা সংবেদনশীল তথ্যের দাবি নেই।",
        ),
        PhishingScenario(
            id = "phish_6",
            sender = "ParcelTrack",
            channel = "SMS",
            timestampLabel = "গতকাল • ১১:০৫ AM",
            messageBody = "আপনার ঠিকানা ভুল থাকায় পার্সেল আটকে আছে। ডেলিভারি পুনরায় নির্ধারণ করতে ৫০ টাকা ফি ও কার্ড তথ্য দিন:",
            previewLink = "https://bd-post-help.top/pay@verify",
            isPhishing = true,
            redFlags = listOf(
                "ডোমেইনের পর '@' চিহ্ন ব্যবহার করে বিভ্রান্তি",
                "সন্দেহজনক .top ডোমেইন",
                "অল্প ফি-এর নামে কার্ড তথ্য হাতিয়ে নেওয়ার কৌশল",
            ),
            explanation = "ডেলিভারি সমস্যার ভান করে ফিশিং লিংক পাঠানো একটি অত্যন্ত প্রচলিত কৌশল। সরাসরি কুরিয়ারের অফিশিয়াল অ্যাপে গিয়ে তথ্য যাচাই করুন।",
        ),
        PhishingScenario(
            id = "phish_7",
            sender = "Gov-Relief-BD",
            channel = "SMS",
            timestampLabel = "আজ • ০৯:০২ AM",
            messageBody = "অভিনন্দন! আপনার নামে সরকারি বিশেষ সহায়তা অনুমোদিত হয়েছে। টাকা তুলতে এখনই রেজিস্ট্রেশন করুন ও পিন দিন।",
            previewLink = "http://gov-aid-claim.click/form",
            isPhishing = true,
            redFlags = listOf(
                "ভুয়া সরকারি প্রেরক নাম",
                "অসুরক্ষিত http:// ও .click ডোমেইন",
                "সহায়তার নামে পিন ও ব্যক্তিগত তথ্য দাবি",
            ),
            explanation = "সরকারি কোনো অনুদান কখনোই অজানা .click লিংকে পিন দিয়ে সংগ্রহ করতে বলা হয় না।",
        ),
        PhishingScenario(
            id = "phish_8",
            sender = "মা",
            channel = "পরিচিত চ্যাট",
            timestampLabel = "আজ • ০১:৩০ PM",
            messageBody = "আজ সন্ধ্যায় বাড়ি ফেরার সময় বাজার থেকে কিছু ফল নিয়ে এসো। কোনো লিংক বা কোড লাগবে না, পৌঁছে ফোন দিও।",
            previewLink = null,
            isPhishing = false,
            redFlags = emptyList(),
            explanation = "পরিচিত ব্যক্তিগত প্রেরকের স্বাভাবিক বার্তা—কোনো চাপ, লিংক বা সংবেদনশীল তথ্যের দাবি নেই।",
        ),
        PhishingScenario(
            id = "phish_9",
            sender = "CloudDrive-Alert",
            channel = "ইমেইল",
            timestampLabel = "৪ দিন আগে",
            messageBody = "আপনার ক্লাউড স্টোরেজ ৯৯% পূর্ণ। সব ছবি আজই মুছে যাবে! বাঁচাতে নিচের ফাইলটি ওপেন করে পুনরায় সাইন-ইন করুন।",
            previewLink = "https://xn--icloud-login.icu/reset",
            isPhishing = true,
            redFlags = listOf(
                "পুনিকোড (xn--) ছদ্মবেশী ডোমেইন",
                "সন্দেহজনক .icu এক্সটেনশন",
                "ছবি মুছে যাওয়ার ভয় দেখিয়ে সাইন-ইন করানো",
            ),
            explanation = "পুনিকোড ডোমেইন দেখতে আসল ওয়েবসাইটের মতো মনে হলেও এটি ভিন্ন সার্ভারে নিয়ে যায়। সরাসরি অফিশিয়াল অ্যাপ থেকে স্টোরেজ দেখুন।",
        ),
        PhishingScenario(
            id = "phish_10",
            sender = "WhatsApp-Invite",
            channel = "SMS",
            timestampLabel = "গতকাল • ০৬:৪৫ PM",
            messageBody = "আপনাকে একটি গোপন নিউজ গ্রুপে যুক্ত করা হয়েছে। বিনামূল্যে সদস্য হতে নিচের লিংকে ট্যাপ করে ভেরিফিকেশন কোড দিন:",
            previewLink = "https://tinyurl.com/wa-secret-grp",
            isPhishing = true,
            redFlags = listOf(
                "সংক্ষিপ্ত লিংক (tinyurl.com) ব্যবহার",
                "অযাচিতভাবে ভেরিফিকেশন কোড চাওয়া",
                "অপরিচিত গ্রুপের প্রলোভন",
            ),
            explanation = "ভেরিফিকেশন কোড শেয়ার করলে আপনার অ্যাকাউন্ট অন্য কারও নিয়ন্ত্রণে চলে যেতে পারে।",
        ),
        PhishingScenario(
            id = "phish_11",
            sender = "IT-Helpdesk",
            channel = "অফিস নোটিশ",
            timestampLabel = "২ দিন আগে",
            messageBody = "আগামী শুক্রবার অফিসের ওয়াই-ফাই রাউটার রক্ষণাবেক্ষণ করা হবে। এ সময় কোনো পাসওয়ার্ড পরিবর্তনের দরকার নেই।",
            previewLink = null,
            isPhishing = false,
            redFlags = emptyList(),
            explanation = "এটি তথ্যমূলক নিরাপদ নোটিশ; এতে কোনো লিংক, ফাইল বা গোপন কোড চাওয়া হয়নি।",
        ),
        PhishingScenario(
            id = "phish_12",
            sender = "bKash-Offer",
            channel = "SMS",
            timestampLabel = "আজ • ০৪:১০ PM",
            messageBody = "ঈদ উপলক্ষে ৫,০০০ টাকা ক্যাশব্যাক জিতেছেন! দাবি করতে নিচের লিংকে গিয়ে পিন ও OTP নিশ্চিত করুন।",
            previewLink = "http://bkash-bonus-2026.buzz/claim",
            isPhishing = true,
            redFlags = listOf(
                "বড় ক্যাশব্যাকের অবিশ্বাস্য প্রলোভন",
                "অসুরক্ষিত http:// ও .buzz ডোমেইন",
                "পিন ও OTP তথ্য চাওয়া হয়েছে",
            ),
            explanation = "মোবাইল ব্যাংকিং প্রতিষ্ঠান কখনোই লিংকে গিয়ে পিন বা OTP দিতে বলে না। অফিশিয়াল অ্যাপ ছাড়া কোনো অফার বিশ্বাস করবেন না।",
        ),
    )

    val helpDirectoryResources = listOf(
        HelpResourceItem(
            id = "help_999",
            title = "জাতীয় জরুরি সেবা (৯৯৯)",
            subtitle = "জরুরি বিপদ বা সাইবার অপরাধে তাৎক্ষণিক যোগাযোগ",
            actionLabel = "ডায়াল করুন",
            uriString = "tel:999",
            isDialAction = true,
        ),
        HelpResourceItem(
            id = "help_accessnow",
            title = "Access Now Digital Security Helpline",
            subtitle = "সাংবাদিক ও মানবাধিকার কর্মীদের জন্য ২৪/৭ সহায়তা",
            actionLabel = "ওয়েবসাইট",
            uriString = "https://www.accessnow.org/help/",
            isDialAction = false,
        ),
        HelpResourceItem(
            id = "help_amnesty",
            title = "Amnesty Tech Security Lab",
            subtitle = "স্পাইওয়্যার গবেষণা ও ফরেনসিক নির্দেশিকা",
            actionLabel = "নির্দেশিকা",
            uriString = "https://securitylab.amnesty.org/",
            isDialAction = false,
        ),
        HelpResourceItem(
            id = "help_google_checkup",
            title = "Google Security Checkup",
            subtitle = "আপনার গুগল অ্যাকাউন্টের ডিভাইস ও লগইন যাচাই করুন",
            actionLabel = "খুলুন",
            uriString = "https://myaccount.google.com/security-checkup",
            isDialAction = false,
        ),
    )

    val sampleSuspiciousChecks = listOf(
        "অফিশিয়াল হোয়াটসঅ্যাপ জরুরি যাচাই: http://wa-check.xyz/otp এখনই ক্লিক করুন!",
        "বিকাশ অ্যাকাউন্ট বন্ধ হয়ে যাবে! পিন ও OTP দিন https://bit.ly/demo-safe-test",
        "বৈঠকের জন্য আগামীকাল সকাল ১০টায় অফিসে দেখা হবে। কোনো লিংক নেই।",
    )

    fun audioScriptForSection(section: AudioSection): String = when (section) {
        AudioSection.Summary ->
            "পেগাসাস স্পাইওয়্যার বিশ্লেষণের মূল সারসংক্ষেপ। ইসরায়েলি প্রতিষ্ঠান এনএসও গ্রুপের তৈরি পেগাসাস অ্যান্ড্রয়েড ও আইওএস উভয় ডিভাইসেই অনুপ্রবেশ করতে সক্ষম। এটি একটি সাধারণ স্মার্টফোনকে সার্বক্ষণিক নজরদারির যন্ত্রে পরিণত করতে পারে। ২০১৯ সালে হোয়াটসঅ্যাপের অডিও কলের দুর্বলতায় প্রায় এক হাজার চারশোর বেশি ডিভাইস আক্রান্ত হয়েছিল। আধুনিক সংস্করণে জিরো-ক্লিক অ্যাটাকের মাধ্যমে ব্যবহারকারীর কোনো ক্লিক বা কল রিসিভ ছাড়াই সংক্রমণ ঘটানো সম্ভব।"
        AudioSection.Surveillance ->
            "নজরদারি ও তথ্য চুরির ক্ষমতা। পেগাসাস পাঠানো ও পাওয়া মেসেজ কপি করতে পারে, ছবি ও ফাইল সংগ্রহ করতে পারে এবং কলের তথ্য রেকর্ড করতে পারে। এটি ব্যবহারকারীর অজান্তেই ক্যামেরা ও মাইক্রোফোন চালু করে ছবি তুলতে ও আশপাশের কথাবার্তা শুনতে পারে এবং লাইভ লোকেশন ট্র্যাকিং করতে পারে। অ্যামনেস্টি ইন্টারন্যাশনালের গবেষণা অনুযায়ী এটি রুট ক্ষমতা নিতে পারে এবং সাধারণ অ্যাপের নেটওয়ার্ক ট্রাফিক ব্যবহার করে।"
        AudioSection.Controversy ->
            "বিতর্ক ও বৈশ্বিক প্রতিক্রিয়া। সন্ত্রাস ও অপরাধ দমনের দাবি থাকলেও বাস্তবে সাংবাদিক, মানবাধিকার কর্মী, বিরোধী রাজনীতিবিদ এবং স্পেনের প্রধানমন্ত্রী পেদ্রো সানচেজসহ কয়েকজন মন্ত্রীর ফোন হ্যাক করার অভিযোগ উঠেছে। পরবর্তীতে যুক্তরাষ্ট্র এনএসও গ্রুপকে কালো তালিকাভুক্ত করে এবং মেটা আইনি পদক্ষেপ নেয়।"
    }
}
