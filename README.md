# AASER AI — Free Intelligence Core
نواة تطبيق Android عربية (RTL) متعددة مزودي الذكاء الاصطناعي.

## المتوفر في هذه المرحلة
- واجهة محادثة أصلية باستخدام Kotlin و Jetpack Compose.
- مزودون: Groq و OpenRouter و Gemini.
- حفظ مفاتيح API محلياً بتشفير AndroidX Security.
- اتصال HTTP أولي بالمزودين.
- GitHub Actions لبناء APK تجريبي.

## البناء
JDK 17 و Android SDK 35 و Gradle 8.9:
```bash
gradle --no-daemon :app:assembleDebug
```
ملف APK: `app/build/outputs/apk/debug/app-debug.apk`

## تنبيه
هذه نواة أولية وليست إصداراً إنتاجياً. لم تُضف بعد الذاكرة الدائمة للمحادثات، اختيار النماذج، الوكلاء والأدوات، تحليل الملفات، البحث، الصوت أو اختبارات الجهاز. توفر الاستدلال المجاني يعتمد على حدود وشروط مزود الخدمة، ولا يمكن ضمانه بلا حدود.


Build validation is configured in `.github/workflows/android-ci.yml` and runs on branch updates.
