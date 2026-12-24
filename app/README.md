# Android Billing

Modul ini adalah aplikasi Android WebView untuk Elvano Station Billing.

## Struktur
- `build.gradle`: konfigurasi modul Android.
- `src/main/AndroidManifest.xml`: manifest aplikasi.
- `src/main/assets/index.html`: UI billing lokal yang dimuat melalui `file:///android_asset/index.html`.
- `src/main/java/id/elvano/station/billing/MainActivity.java`: Activity WebView.

## Build
Build dilakukan dari root repository melalui GitHub Actions workflow `.github/workflows/build-apk.yml`. Jangan memindahkan file Gradle root tanpa memperbarui workflow.
