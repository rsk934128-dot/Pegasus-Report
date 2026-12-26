<div align="center">

<img src="app/src/main/res/drawable/pegasus_icon_fg.jpg" alt="পেগাসাস রিপোর্ট লোগো" width="110" style="border-radius: 24px;" />

# পেগাসাস রিপোর্ট (Pegasus Report)

**স্পাইওয়্যার সচেতনতা, জিরো-ক্লিক বিশ্লেষণ ও প্রাথমিক ডিভাইস নিরাপত্তা অ্যাপ**  
*An offline-first Bengali Android security awareness & educational defense app built with Jetpack Compose & Material 3.*

<br />

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2026.06.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-Obsidian_Dark-2DD4BF?style=for-the-badge&logo=materialdesign&logoColor=black)
![Min SDK](https://img.shields.io/badge/Min_SDK-24-3DDC84?style=for-the-badge&logo=android&logoColor=black)
![Target SDK](https://img.shields.io/badge/Target_SDK-37-E5384B?style=for-the-badge&logo=android&logoColor=white)
![Privacy](https://img.shields.io/badge/Privacy-Offline--First-F5A623?style=for-the-badge)

</div>

---

<p align="center">
  <img src="app/src/main/res/drawable/img_hero_pegasus.jpg" alt="পেগাসাস রিপোর্ট হিরো ব্যানার" width="100%" />
</p>

## 📖 পরিচিতি (Overview)

**পেগাসাস রিপোর্ট** একটি আধুনিক, বাংলা-প্রধান সাইবার নিরাপত্তা সচেতনতা ও শিক্ষামূলক অ্যান্ড্রয়েড অ্যাপ। ইসরায়েলি প্রতিষ্ঠান এনএসও গ্রুপ-এর আলোচিত নজরদারি স্পাইওয়্যার **পেগাসাস (Pegasus)** কীভাবে কাজ করে, জিরো-ক্লিক আক্রমণ কী, র‍্যাম-ভিত্তিক মেমোরি ত্রুটি কীভাবে ঘটে এবং একজন সাধারণ ব্যবহারকারী কীভাবে নিজের স্মার্টফোনের প্রাথমিক নিরাপত্তা যাচাই ও সুরক্ষা অভ্যাস গড়ে তুলতে পারেন—তা সহজ বাংলায়, ইন্টারঅ্যাকটিভ ভিজ্যুয়ালাইজেশন ও বাস্তব ডিভাইস টুলের মাধ্যমে তুলে ধরা হয়েছে।

> **স্বচ্ছতা নীতি (Transparency):** কোনো ব্যক্তিগত তথ্য বাইরে পাঠানো হয় না। অ্যাপে কোনটি **বাস্তব ডিভাইস টুল** এবং কোনটি **শিক্ষামূলক ধারণাগত মডেল (Simulation)**—তা প্রতিটি অংশেই স্পষ্টভাবে চিহ্নিত করা আছে।

---

## 🖼️ ভিজ্যুয়াল গ্যালারি (Visual Showcase)

| জিরো-ক্লিক মেমোরি দুর্নীতি ল্যাব | সক্রিয় সুরক্ষা ও লিংক বিশ্লেষণ টুলস |
| :---: | :---: |
| <img src="docs/images/readme_memory_lab.jpg" alt="RAM Memory Corruption Lab" width="100%" /> | <img src="docs/images/readme_defense_tools.jpg" alt="Security Defense & Link Scanner" width="100%" /> |
| **বাফার ওভারফ্লো** ও **ইউজ-আফটার-ফ্রি** কৌশলের ৫ ধাপের অ্যানিমেটেড RAM লেআউট ও ওএস সুরক্ষা (`Bounds / Canary / ASLR`) টগল। | অফলাইন লিংক/এসএমএস পরীক্ষক, রঙিন URL অ্যানাটমি ল্যাব এবং শিক্ষামূলক নেটওয়ার্ক অ্যানোমালি স্পার্কলাইন। |

| জিরো-ক্লিক আক্রমণের কৌশল | র‍্যাম অবস্থান ও ছদ্মবেশী ট্রাফিক | বৈশ্বিক বিতর্ক ও প্রতিক্রিয়া |
| :---: | :---: | :---: |
| <img src="app/src/main/res/drawable/img_zero_click.jpg" alt="Zero-Click Mechanics" width="100%" /> | <img src="app/src/main/res/drawable/img_ram_stealth.jpg" alt="RAM Stealth" width="100%" /> | <img src="app/src/main/res/drawable/img_dossier_shield.jpg" alt="Global Dossier Shield" width="100%" /> |
| ক্লিক বা কল রিসিভ ছাড়াই কীভাবে মেসেজিং পার্সার ব্যবহার করে অনুপ্রবেশ ঘটে। | অস্থায়ী র‍্যাম মেমোরিতে অবস্থানের কারণে নিয়মিত রিস্টার্টের গুরুত্ব। | সাংবাদিক, মানবাধিকার কর্মী ও রাষ্ট্রপ্রধানদের ঘিরে আন্তর্জাতিক তদন্ত ও পদক্ষেপ। |

---

## ✨ মূল বৈশিষ্ট্যসমূহ (Key Features)

### ১. সারসংক্ষেপ (Overview)
- **এডিটোরিয়াল হিরো ডসিয়ার:** পেগাসাসের মূল ঝুঁকি ও গুরুত্বপূর্ণ পরিসংখ্যান এক নজরে।
- **বাংলা অডিও বর্ণনা (Text-to-Speech):** অন-ডিভাইস TTS-এ পুরো সারসংক্ষেপ শোনার সুবিধা; অন্য ট্যাবে গেলেও **মিনি অডিও প্লেয়ার** সক্রিয় থাকে।
- **নজরদারি ক্ষমতা কার্ড (২×২):** মেসেজ, কল, ক্যামেরা/মাইক্রোফোন ও লাইভ লোকেশন ট্র্যাকিংয়ের বিস্তারিত ও প্রতিরোধ পরামর্শ (Modal Bottom Sheet)।
- **স্বচ্ছতা তালিকা ও গবেষণা সূত্র:** বাস্তব টুল বনাম শিক্ষামূলক উদাহরণের স্পষ্ট বিভাজন এবং যাচাইকৃত আন্তর্জাতিক সূত্রের সরাসরি লিংক।

### ২. আক্রমণের কৌশল (Mechanics)
- **ইন্টারঅ্যাকটিভ অ্যাটাক ফ্লো ভিজ্যুয়ালাইজার:** জিরো-ক্লিক বনাম স্পিয়ার ফিশিং ধাপগুলোর স্বয়ংক্রিয় ও ম্যানুয়াল প্রদর্শনী।
- **জিরো-ক্লিক মেমোরি দুর্নীতি ল্যাব (New):**
  - **বাফার ওভারফ্লো (Buffer Overflow)** ও **ইউজ-আফটার-ফ্রি (Use-After-Free)** ধারণাগত সিমুলেশন।
  - ৬-ঘরের অ্যানিমেটেড RAM স্ট্যাক/হিপ লেআউট ও কন্ট্রোল-ফ্লো `Canvas` ডায়াগ্রাম।
  - **আধুনিক ওএস সুরক্ষা টগল** (`Bounds Check / Stack Canary / ASLR`) চালু করে প্রতিরোধ দেখার সুযোগ।
- **বিবর্তন টাইমলাইন:** ২০১৬ থেকে আধুনিক জিরো-ক্লিক সংস্করণ পর্যন্ত পর্যায়ক্রমিক বিবরণ।
- **র‍্যাম রিস্টার্ট প্রভাব ডেমো:** রিস্টার্টে অস্থায়ী মেমোরি পরিষ্কারের ধারণাগত প্রদর্শনী।

### ৩. প্রতিরক্ষা (Defense — ৩টি সাব-ট্যাব)
- **যাচাই (Audit):**
  - অ্যান্ড্রয়েডের উন্মুক্ত নিরাপত্তা সেটিংস (OS সংস্করণ, সিকিউরিটি প্যাচ, স্ক্রিন লক, ডেভেলপার অপশন) পড়ে **নিরাপত্তা স্কোর** ও **স্কোর ট্রেন্ড স্পার্কলাইন**।
  - প্রকৃত ডিভাইস সচল সময় (`SystemClock.elapsedRealtime()`) ও ম্যানুয়াল রিস্টার্ট ধারাবাহিকতা (Streak) ট্র্যাকার।
  - এক ট্যাপে সাধারণ টেক্সট নিরাপত্তা প্রতিবেদন এক্সপোর্ট/শেয়ার।
- **টুলস (Tools):**
  - **অফলাইন লিংক ও এসএমএস ঝুঁকি পরীক্ষক:** `http://`, `.xyz`/`.top`/`.icu`, পুনিকোড (`xn--`), সরাসরি IP, `@` বিভ্রান্তি, শর্টেনার ও জরুরি চাপের শব্দ শনাক্তকরণ।
  - **ওয়ান-ট্যাপ পেস্ট ও স্ক্যান** এবং অন্য অ্যাপ থেকে **Share-to-Scan** (`ACTION_SEND`) সাপোর্ট।
  - **শিক্ষামূলক লিংক বিশ্লেষণ ল্যাব (URL Anatomy):** নিরাপদ, ফিশিং ও ছদ্মবেশী লিংকের প্রতিটি অংশ রঙিনভাবে ভেঙে শেখা এবং এক ট্যাপে পরীক্ষকে চালানো।
  - **ডিভাইস লক সুরক্ষিত স্ক্যান হিস্ট্রি:** পিন/প্যাটার্ন/বায়োমেট্রিক (`KeyguardManager`) দিয়ে সাম্প্রতিক স্ক্যান তালিকা লক রাখা।
  - **শিক্ষামূলক নেটওয়ার্ক ল্যাব (Safety Simulation):** কৃত্রিম (RFC-5737 ও `.example`) ডেটা ব্যবহার করে সন্দেহজনক বিকন অ্যানোমালি স্পার্কলাইন, ফিল্টারিং, উদাহরণ অ্যালার্ট ও সিমুলেটেড ব্লক অনুশীলন।
  - **সাপ্তাহিক রিস্টার্ট রিমাইন্ডার:** `AlarmManager` ভিত্তিক নিয়মিত নোটিফিকেশন ও টেস্ট অ্যালার্ট।
  - **অ্যাপ পারমিশন নিরীক্ষা:** Play-policy সম্মত `<queries>` ব্যবহার করে ক্যামেরা, মাইক ও লোকেশন অনুমতিপ্রাপ্ত অ্যাপ তালিকা।
- **চেকলিস্ট (Checklist):**
  - ফোন সংক্রমিত সন্দেহ হলে **৬ ধাপের জরুরি সাড়া প্রোটোকল**।
  - **জরুরি সহায়তা ডিরেক্টরি:** `999` ডায়াল (`ACTION_DIAL`) ও বিশ্বস্ত ডিজিটাল নিরাপত্তা হেল্পলাইন।
  - স্থায়ীভাবে সংরক্ষিত ব্যক্তিগত নিরাপত্তা অভ্যাস চেকলিস্ট (`DataStore`)।

### ৪. প্রতিবেদন (Report — ৩টি সাব-ট্যাব)
- **ঘটনা (Cases):** ফিল্টারযোগ্য ও বুকমার্কযোগ্য গুরুত্বপূর্ণ কেস ফাইলসমূহ।
- **চ্যালেঞ্জ (Challenge):** **১২টি বাস্তবসম্মত ফিশিং শনাক্তকরণ সিনারিও** ও **৫ প্রশ্নের সচেতনতা কুইজ** (সেরা স্কোর সংরক্ষণসহ)।
- **পরিভাষা (Glossary):** অনুসন্ধানযোগ্য বাংলা-ইংরেজি সাইবার নিরাপত্তা অভিধান।

### আরামদায়ক ব্যবহার ও শেয়ারিং
- প্রথম ব্যবহারে স্কিপযোগ্য **৩ কার্ডের পরিচয় ট্যুর** (সেটিংস থেকে পুনরায় দেখা যায়)।
- লেখার আকার স্লাইডার (`Aa`), **Obsidian Dark / Editorial Light** থিম টগল এবং **সকল স্থানীয় তথ্য মুছে ফেলার** গোপনীয়তা নিয়ন্ত্রণ।
- **বাংলা PNG নিরাপত্তা কার্ড** (`1080×1350`) শেয়ার, **হোম-স্ক্রিন উইজেট** (সর্বশেষ অডিট স্কোরসহ) এবং **লঞ্চার কুইক শর্টকাট**।

---

## 🔍 স্বচ্ছতা ম্যাট্রিক্স (Real Tools vs. Educational Demos)

| মডিউল | ধরন | কীভাবে কাজ করে |
| :--- | :---: | :--- |
| ডিভাইস নিরাপত্তা যাচাই ও আপটাইম | **বাস্তব টুল** | অ্যান্ড্রয়েডের উন্মুক্ত সিস্টেম সেটিংস ও `SystemClock` পড়ে |
| অ্যাপ পারমিশন নিরীক্ষা | **বাস্তব টুল** | `PackageManager` ও `<queries>` দিয়ে অনুমতি যাচাই করে |
| অফলাইন লিংক পরীক্ষক ও ডিভাইস লক | **বাস্তব টুল** | ডিভাইসেই হিউরিস্টিক স্ক্যান ও `KeyguardManager` লক ব্যবহার করে |
| রিস্টার্ট রিমাইন্ডার | **বাস্তব টুল** | `AlarmManager` ও `Notification` API ব্যবহার করে |
| জিরো-ক্লিক মেমোরি দুর্নীতি ল্যাব | **শিক্ষামূলক** | ধারণাগত RAM লেআউট ও কন্ট্রোল-ফ্লো অ্যানিমেশন (কোনো মেমোরি পড়ে না) |
| নেটওয়ার্ক অ্যানোমালি ল্যাব | **শিক্ষামূলক** | RFC-5737 / `.example` কৃত্রিম ডেটা (কোনো প্যাকেট ইন্টারসেপ্ট করে না) |

---

## 🛠️ প্রযুক্তি ও আর্কিটেকচার (Tech Stack)

- **ভাষা ও UI:** Kotlin (`2.4.21`), Jetpack Compose (`BOM 2026.06.01`), Material Design 3
- **আর্কিটেকচার:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`)
- **লোকালাইজেশন ও টাইপোগ্রাফি:** স্থানীয়ভাবে বান্ডেল করা বাংলা ফন্ট (`Hind Siliguri`, `Noto Sans Bengali`, `JetBrains Mono`)
- **সংরক্ষণ ও সিস্টেম API:** Jetpack `DataStore Preferences`, `AlarmManager`, `TextToSpeech`, `KeyguardManager`, `FileProvider`, `AppWidgetProvider`
- **ইমেজ লোডিং:** `Coil Compose 2.7.0`
- **টেস্টিং:** JUnit 4, Kotlin Coroutines Test, **Robolectric 4.16.1** (SDK 36), Compose UI Test
- **নূন্যতম অনুমতি:** `POST_NOTIFICATIONS` (রিমাইন্ডার অপশনাল, API 33+), `RECEIVE_BOOT_COMPLETED` — কোনো `QUERY_ALL_PACKAGES`, `CALL_PHONE` বা অপ্রয়োজনীয় স্টোরেজ অনুমতি নেই।

---

## 📁 প্রজেক্ট স্ট্রাকচার (Project Structure)

```text
.
├── docs/images/                      # README-এর জন্য কাস্টম গ্রাফিক্স
│   ├── readme_memory_lab.jpg
│   └── readme_defense_tools.jpg
├── app/src/main/
│   ├── java/com/example/
│   │   ├── MainActivity.kt           # নেভিগেশন, ইনটেন্ট রাউটিং, মিনি অডিও প্লেয়ার
│   │   ├── data/                     # মডেল, কনটেন্ট, DataStore, মেমোরি ও এডুকেশনাল ল্যাব ডেটা
│   │   ├── security/                 # লিংক অ্যানালাইজার, পারমিশন অডিটর, নেটওয়ার্ক সিমুলেটর, TTS
│   │   ├── widget/                   # হোম-স্ক্রিন উইজেট প্রোভাইডার
│   │   └── ui/
│   │       ├── theme/                # Obsidian Dark / Light কালার সিস্টেম ও ফন্ট
│   │       ├── viewmodel/            # ReportViewModel ও UiState
│   │       ├── screens/              # Overview, Mechanics, Defense, Report স্ক্রিন
│   │       └── components/           # Canvas চার্ট, মেমোরি ল্যাব, URL অ্যানাটমি, নেটওয়ার্ক ল্যাব
│   └── res/
│       ├── drawable/                 # অ্যাপ ইলাস্ট্রেশন ও অ্যাডাপটিভ আইকন
│       ├── font/                     # Hind Siliguri, Noto Sans Bengali, JetBrains Mono
│       ├── layout/ & xml/            # উইজেট, শর্টকাট ও FileProvider কনফিগারেশন
│       └── values/                   # strings.xml, colors.xml
└── app/src/test/java/com/example/    # ইউনিট ও Robolectric Compose UI টেস্ট
```

---

## 🚀 বিল্ড ও টেস্ট (Build & Test)

```bash
# ডিবাগ APK বিল্ড করুন
./gradlew assembleDebug

# সব ইউনিট ও Robolectric Compose UI টেস্ট চালান
./gradlew :app:testDebugUnitTest
```

**প্রয়োজনীয়তা:** Android Studio (AGP `9.1.1`), JDK 11+, Min SDK `24`, Compile/Target SDK `37`.

---

## 📦 GitHub থেকে স্বয়ংক্রিয় APK রিলিজ (CI/CD)

এই রিপোজিটরিতে [`.github/workflows/release-apk.yml`](.github/workflows/release-apk.yml) কনফিগার করা আছে। নতুন ভার্সন ট্যাগ পুশ করলেই টেস্ট চালিয়ে APK/AAB ও `SHA256SUMS.txt` সহ **GitHub Release** স্বয়ংক্রিয়ভাবে তৈরি হবে:

```bash
git tag v1.0.0
git push origin v1.0.0
```

- Release signing সিক্রেট (`RELEASE_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`) সেট থাকলে **সাইনড Release APK ও AAB** তৈরি হবে।
- সিক্রেট না থাকলেও নিরাপদে **Debug APK** রিলিজ হবে যাতে দ্রুত ইনস্টল ও টেস্ট করা যায়।
- বিস্তারিত ধাপে ধাপে নির্দেশিকা: [`.github/RELEASE_GUIDE.md`](.github/RELEASE_GUIDE.md)

---

## 📚 যাচাইকৃত গবেষণা সূত্র (References)

- [Amnesty International Tech Security Lab](https://securitylab.amnesty.org/) — পেগাসাস ফরেনসিক গবেষণা ও সূচক (IoC)
- [The Citizen Lab (University of Toronto)](https://citizenlab.ca/) — নজরদারি স্পাইওয়্যার তদন্ত
- [Google Project Zero](https://googleprojectzero.blogspot.com/) — জিরো-ক্লিক ও মেমোরি নিরাপত্তা গবেষণা
- [U.S. Dept. of Commerce — BIS](https://www.bis.gov/) — Entity List ঘোষণা

---

<div align="center">

**⚠️ সতর্কতা / Disclaimer**  
*এই অ্যাপটি শুধুমাত্র ডিজিটাল নিরাপত্তা সচেতনতা ও শিক্ষামূলক উদ্দেশ্যে নির্মিত। পেগাসাসের মতো উন্নত স্পাইওয়্যার চূড়ান্তভাবে শনাক্ত করতে বিশেষায়িত ফরেনসিক বিশ্লেষণের প্রয়োজন হয়। অ্যাপে প্রদর্শিত মেমোরি দুর্নীতি ও নেটওয়ার্ক ল্যাব সম্পূর্ণ ধারণাগত সিমুলেশন—কোনো ক্ষতিকারক কোড বা প্রকৃত প্যাকেট ইন্টারসেপশন এতে অন্তর্ভুক্ত নেই।*

</div>
