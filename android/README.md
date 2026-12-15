# تطبيق الأندرويد — بناء وتوقيع

## الفكرة الأمنية

- **مفيش صلاحية إنترنت خالص** في التطبيق. الواجهة كلها متخزنة جوه الـAPK في `app/src/main/assets/www`
  وبتتقدّم من أصل ثابت `https://masareef.local/` عن طريق `shouldInterceptRequest` — مفيش أي طلب شبكة.
- الفلترة على مرسلين البنوك بتتحصل في جافا (`SmsBridge.buildSelection`): قائمة المرسلين محفوظة في
  `SharedPreferences` جوه التطبيق، والاستعلام بيتبني عليها بس، ورموز `%` و `_` بتتشال من كل رمز.
- التحليل (المبلغ/النوع/التاجر) في `assets/www/js/sms.js` — ملف جوه التطبيق، مش صفحة بتتحمّل من النت.

## مهم بعد أي تعديل للواجهة

التطبيق مش بيحمّل الموقع، فنسخة الواجهة اللي جواه لازم تتحدّث:

```bash
sh android/sync-assets.sh     # ينسخ index.html/app.css/js/icons/fonts -> assets/www
```

## البناء

محتاج JDK 17، Android SDK (platforms;android-34 + build-tools;34.0.0)، Gradle 8.7، ومفتاح التوقيع.

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
export BUILD_NUMBER=3                  # لازم يزيد كل نسخة
export KEYSTORE_FILE=/path/to/release.jks
export KEYSTORE_PASSWORD=...
export KEY_ALIAS=masareef
export KEY_PASSWORD=...
cd android && gradle assembleRelease --no-daemon
# الناتج: app/build/outputs/apk/release/app-release.apk
```

مفتاح التوقيع مش في الريبو (الريبو عام). نسخه مسجّلة في أسرار الريبو:
`ANDROID_KEYSTORE_B64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.

لو المفتاح اتغيّر، الأندرويد هيرفض التحديث فوق النسخة المثبتة: لازم تصدير نسخة، مسح التطبيق،
تثبيت الجديد، استيراد النسخة.

## التحقق قبل النشر

```bash
aapt dump permissions app-release.apk     # لازم مفيش android.permission.INTERNET
unzip -l app-release.apk | grep assets/www
apksigner verify --print-certs app-release.apk
```
