# GitHub থেকে APK রিলিজ গাইড (পেগাসাস রিপোর্ট)

এই প্রজেক্টে `.github/workflows/release-apk.yml` যুক্ত করা হয়েছে, যা স্বয়ংক্রিয়ভাবে:
1. সব ইউনিট ও Robolectric Compose UI টেস্ট চালায়।
2. সিক্রেট সেট থাকলে **সাইনড Release APK ও AAB** বিল্ড করে (না থাকলে নিরাপদে **Debug APK** বিল্ড করে যাতে সঙ্গে সঙ্গে টেস্ট করা যায়)।
3. `SHA256SUMS.txt` চেকসাম তৈরি করে এবং **GitHub Releases**-এ ডাউনলোডযোগ্য ফাইল হিসেবে প্রকাশ করে।

---

## ধাপ ১: AI Studio থেকে GitHub-এ পুশ করুন

চ্যাটের **GitHub** বাটনে ক্লিক করে আপনার রিপোজিটরিতে প্রজেক্টটি যুক্ত ও পুশ করুন।

---

## ধাপ ২: (ঐচ্ছিক কিন্তু প্রোডাকশনের জন্য জরুরি) Release Signing Secrets যোগ করুন

প্রথমবার টেস্টের জন্য কোনো সিক্রেট ছাড়াই GitHub Actions চলবে এবং **Debug APK** রিলিজ করবে। স্থায়ী প্রোডাকশন APK/AAB চাইলে আপনার কম্পিউটারে একটি কীস্টোর তৈরি করুন:

```bash
keytool -genkeypair -v -keystore my-upload-key.jks \
  -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

> **গুরুত্বপূর্ণ:** `alias` অবশ্যই **`upload`** রাখবেন (এটি `app/build.gradle.kts`-এর `release` signing config-এর সাথে মিলবে)।

এরপর কীস্টোরটিকে Base64-এ রূপান্তর করুন:

```bash
# Linux / macOS
base64 -w 0 my-upload-key.jks > keystore.b64

# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Content keystore.b64
```

এবার GitHub রিপোজিটরির **Settings → Secrets and variables → Actions → New repository secret**-এ নিচের ৩টি সিক্রেট যোগ করুন:

| Secret Name | Value |
| :--- | :--- |
| `RELEASE_KEYSTORE_BASE64` | `keystore.b64` ফাইলের সম্পূর্ণ টেক্সট |
| `STORE_PASSWORD` | কীস্টোরের পাসওয়ার্ড |
| `KEY_PASSWORD` | `upload` কী-এর পাসওয়ার্ড |

> **সতর্কতা:** কখনোই `.jks` ফাইল বা পাসওয়ার্ড GitHub-এ সরাসরি কমিট করবেন না।

---

## ধাপ ৩: নতুন APK রিলিজ প্রকাশ করুন

### পদ্ধতি ক: গিট ট্যাগ দিয়ে (স্বয়ংক্রিয় — প্রস্তাবিত)

```bash
git tag v1.0.0
git push origin v1.0.0
```

ট্যাগ পুশ করার সাথে সাথেই **Actions** ট্যাবে বিল্ড শুরু হবে এবং সম্পন্ন হলে **Releases** পাতায় `pegasus-report-v1.0.0-*.apk` ও `SHA256SUMS.txt` দেখা যাবে।

### পদ্ধতি খ: GitHub Actions থেকে সরাসরি (ম্যানুয়াল)

1. রিপোজিটরির **Actions** ট্যাবে যান।
2. বাম দিক থেকে **Build & Release Android APK** নির্বাচন করুন।
3. **Run workflow** বাটনে ক্লিক করে চাইলে `release_tag` (যেমন `v1.0.0`) লিখে চালান।

---

## SHA-256 চেকসাম যাচাই

```bash
sha256sum -c SHA256SUMS.txt
```
