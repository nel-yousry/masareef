# مصاريفي — تطبيق أندرويد native

Kotlin + Jetpack Compose + Room. مفيش WebView، ومفيش صلاحية إنترنت.

## الشاشات (المرحلة 1)

- الرئيسية: ملخص الشهر، المظاريف، آخر الحركات.
- الحركات: كل حركات الشهر، مقسّمة بالأيام، سحب لليسار للمسح + «تراجع».
- إضافة/تعديل: شيت سفلي بمبلغ ولوحة أرقام جوه التطبيق، تصنيفات، ملاحظة.
- الإعدادات: الوضع الليلي، مسح البيانات.

## البناء

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk      # platforms;android-34 + build-tools;34.0.0
export BUILD_NUMBER=11                        # لازم يزيد كل نسخة
export KEYSTORE_FILE=/path/to/release.jks
export KEYSTORE_PASSWORD=...
export KEY_ALIAS=masareef
export KEY_PASSWORD=...
cd android && gradle assembleRelease --no-daemon
```

Gradle 8.7 + AGP 8.5.2 + Kotlin 1.9.24 + KSP 1.9.24-1.0.20 + Compose compiler 1.5.14.

مفتاح التوقيع مش في الريبو. نسخه في أسرار الريبو:
`ANDROID_KEYSTORE_B64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.

## أمان

- مفيش `android.permission.INTERNET` في المانيفست. التطبيق مش قادر يعمل أي طلب شبكة.
- `READ_SMS` موجود للمرحلة الجاية (قراءة رسايل البنك)، وبيتطلب من المستخدم وقت الاستخدام.

## ناقص (المراحل الجاية)

إشعارات + تذكير يومي، ودجت على الشاشة، اختصارات الأيقونة، قراءة رسايل البنك،
المحافظ، التقارير، الأهداف، استيراد نسخة المتصفح.
