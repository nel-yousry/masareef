# تطبيق الأندرويد — بناء وتوقيع

الـAPK بيتبني محليًا (مش على GitHub Actions) لأن التوكن المستخدم في الرفع مالوش صلاحية `workflow`.

## اللي محتاجه

- JDK 17 (`JAVA_HOME`)
- Android SDK: `platforms;android-34` + `build-tools;34.0.0` (`ANDROID_HOME`)
- Gradle 8.7
- مفتاح التوقيع: `android/keystore` غير موجود في الريبو (عام). المفتاح الحالي متسجّل في أسرار الريبو:
  `ANDROID_KEYSTORE_B64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.

## خطوات البناء

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
export BUILD_NUMBER=2                  # لازم يزيد كل نسخة
export KEYSTORE_FILE=/path/to/release.jks
export KEYSTORE_PASSWORD=...
export KEY_ALIAS=masareef
export KEY_PASSWORD=...
cd android && gradle assembleRelease --no-daemon
# الناتج: app/build/outputs/apk/release/app-release.apk
```

## ملاحظات

- التطبيق WebView بيفتح `https://nel-yousry.github.io/masareef/` — أي تحديث للواجهة بيوصل تلقائيًا من غير APK جديد.
- الجسر `MasareefSms` هو اللي بيوفّر قراءة الرسائل وحفظ النسخة الاحتياطية.
- لو المفتاح اتغيّر، الأندرويد هيرفض التحديث فوق النسخة المثبتة: لازم تصدير نسخة من التطبيق، مسحه، تثبيت الجديد، استيراد النسخة.
