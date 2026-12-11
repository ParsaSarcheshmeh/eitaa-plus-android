<div dir="rtl">

<p align="center">
  <a href="README.md"><strong>🇬🇧 English</strong></a> • <strong>🇮🇷 فارسی (Persian)</strong>
</p>

# ایتا پلاس نسخه اندروید (`v1.0.2`)

کلاینت **۱۰۰٪ بومی اندروید با Kotlin + Jetpack Compose (Material 3)** و هسته ضدردیاب **Rust JNI** (`eitaa_plus_core`) — بدون WebView و سازگار با تمامی پردازنده‌ها (`arm64-v8a`، `armeabi-v7a`، `x86_64`).

> [!IMPORTANT]
> **سلب مسئولیت (غیررسمی و مستقل):**
> **ایتا پلاس** یک پروژه مستقل، غیررسمی و متن‌باز است و **هیچ‌گونه وابستگی، تاییدیه، حمایت یا ارتباط رسمی با ایتا (پیام‌رسان ایتا) ندارد**. تمامی نام‌ها، نشان‌ها و علائم تجاری متعلق به مالکان اصلی آن‌هاست. استفاده از این برنامه با مسئولیت کاربر است.

به دنبال نسخه **دسکتاپ** (لینوکس / ویندوز) هستید؟ مخزن جداگانه **`eitaa-plus-desktop`** (`Eitaa-Client`) را ببینید.

---

## تصاویر برنامه (دسکتاپ و موبایل)

### نسخه دسکتاپ
![نسخه دسکتاپ ایتا پلاس](docs/screenshots/desktop.png)

### نسخه موبایل (Kotlin + Jetpack Compose و مرکز حریم خصوصی)
| گفتگو و پس‌زمینه زنده | مرکز حریم خصوصی سیگنال‌طور |
|:---:|:---:|
| ![نسخه موبایل ایتا پلاس](docs/screenshots/mobile.png) | ![مرکز امنیت ایتا پلاس](docs/screenshots/mobile-security.png) |



---

## تفاوت‌های ایتا پلاس با نسخه رسمی ایتا

| قابلیت | ایتا پلاس (`v1.0.2`) | نسخه رسمی ایتا |
| :--- | :---: | :---: |
| **فایروال ضدردیاب و تبلیغات** (مسدودسازی `etrack.eitaa.com`، `plausible.eitaa.com`، `crashReport`، `statAd`) | ✅ فایروال محلی Rust + شمارنده زنده | ❌ ارسال گزارش خطا، آمار و SDKهای تبلیغاتی |
| **حالت روح (Ghost Mode)** (خواندن پیام بدون ارسال تیک خواندن و وضعیت تایپ) | ✅ کلید سریع یک‌لمسی | ❌ ندارد |
| **گاوصندوق ضدحذف (Anti-Delete Vault)** (ذخیره محلی پیام‌های حذف‌شده) | ✅ آرشیو اختصاصی در هر گفتگو | ❌ پیام‌های حذف‌شده پاک می‌شوند |
| **حذف خودکار EXIF و موقعیت GPS رسانه‌ها** | ✅ پاکسازی خودکار متادیتا قبل از ارسال | ❌ ندارد |
| **سپر سخت‌افزاری صفحه (`FLAG_SECURE`)** | ✅ مسدودسازی اسکرین‌شات و ضبط صفحه | ❌ قابل تنظیم نیست |
| **حالت استریمر و صفحه مخفی (Boss Key Decoy)** | ✅ محوسازی پیش‌نمایش‌ها + صفحه یادداشت مخفی | ❌ ندارد |
| **چرخش شناسه ناشناس دستگاه و پاکسازی اضطراری (Panic Wipe)** | ✅ تغییر هش دستگاه و پاکسازی فوری | ❌ شناسه ثابت دستگاه |
| **نگهبان لینک و حذف پارامترهای ردیابی (`utm_*` / `fbclid`)** | ✅ پاکسازی لینک‌ها و هشدار فیشینگ Punycode | ❌ بازکردن مستقیم لینک |
| **حباب شناور تماس گروهی ایتا (Floating PIP) و تستر میکروفون** | ✅ حباب شناور قابل جابه‌جایی روی همه صفحات | ❌ قفل در حالت تمام‌صفحه |
| **۶ پوسته بومی، تغییر آیکون و پس‌زمینه‌های زنده GPU** | ✅ ۶ تم، ۶ آیکون اختصاصی، ۴ پس‌زمینه زنده | ❌ امکانات ظاهری محدود |
| **پیام‌های ذخیره‌شده تعاملی و یادداشت سریع** | ✅ ثبت یادداشت سریع و پرش به پیام‌های نشان‌شده | ⚠️ فقط چت ساده ذخیره‌شده |
| **چیدمان هوشمند برای همه صفحه‌نمایش‌ها** | ✅ موبایل، تاشو، تبلت دو‌ستونه و دسکتاپ | ⚠️ چیدمان ثابت |
| **متن‌باز با موتور بومی (بدون WebView)** | ✅ کد قابل بررسی Rust + Kotlin Compose / `iced` | ❌ متن‌بسته |

---

## ساخت از سورس (اندروید)

<div dir="ltr">

```bash
# 1. Cross-compile Rust JNI core for all 3 Android ABIs
cd native-core
cargo build --release --target aarch64-linux-android
cargo build --release --target armv7-linux-androideabi
cargo build --release --target x86_64-linux-android

# 2. Copy shared libraries into jniLibs
mkdir -p ../app/src/main/jniLibs/{arm64-v8a,armeabi-v7a,x86_64}
cp target/aarch64-linux-android/release/libeitaa_plus_core.so ../app/src/main/jniLibs/arm64-v8a/
cp target/armv7-linux-androideabi/release/libeitaa_plus_core.so ../app/src/main/jniLibs/armeabi-v7a/
cp target/x86_64-linux-android/release/libeitaa_plus_core.so ../app/src/main/jniLibs/x86_64/

# 3. Build release APK
cd ..
gradle assembleRelease
```

</div>

- **شناسه بسته (Package ID):** `ir.unofficial.eitaaplus`
- **معماری‌های پشتیبانی‌شده:** `arm64-v8a`، `armeabi-v7a`، `x86_64` (اندروید ۷.۰ و بالاتر / API 24+)


## مجوز (License)

تحت مجوز MIT — فایل [LICENSE](LICENSE) را ببینید.

</div>
