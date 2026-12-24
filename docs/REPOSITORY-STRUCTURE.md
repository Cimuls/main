# Peta Repository Elvano Station

Dokumen ini menjelaskan lokasi file dan batas antarbagian agar pemeliharaan tidak salah sasaran.

## 1. Website publik

Entry point: `/index.html`

Halaman tambahan di root:
- `booking.html` dan `booking.js`
- `member.html` dan `member.js`
- `tournament.html`
- `admin.html` dan `admin.js`

Dependensi bersama:
- `style.css`
- `config.js`
- `supabase-client.js`
- `assets/`

**Catatan:** beberapa halaman memakai path relatif dari root. Memindahkan file ke subfolder dapat memutus CSS, JavaScript, gambar, navigasi, atau URL publik. Pertahankan lokasi sampai seluruh referensi diuji.

## 2. Android Billing

Folder: `/app/`

- `app/build.gradle`: konfigurasi modul Android.
- `app/src/main/AndroidManifest.xml`: deklarasi aplikasi.
- `app/src/main/assets/index.html`: halaman billing yang dikemas ke APK.
- `app/src/main/java/id/elvano/station/billing/MainActivity.java`: Activity native.

Konfigurasi Gradle tingkat proyek tetap di root:
- `build.gradle`
- `settings.gradle`
- `gradle.properties`

Workflow build: `.github/workflows/build-apk.yml`.

## 3. Database

Folder: `/supabase/`

- `schema.sql`: skema dasar.
- `migrations/`: perubahan skema berurutan berdasarkan timestamp.

Tambahkan migration baru untuk perubahan berikutnya. Jangan menimpa migration lama yang mungkin sudah berjalan di database.

## 4. Aset visual

Folder: `/assets/`

Berisi logo, maskot, dan poster. Beberapa nama file logo saat ini merupakan alias dengan isi gambar yang sama dan mungkin masih dipakai oleh halaman berbeda. Jangan menghapus alias sebelum pencarian referensi selesai.

## 5. Prinsip aman saat merapikan

- Root tetap menjadi sumber GitHub Pages.
- Jangan menyamakan website dengan HTML billing Android.
- Jangan memindahkan file tanpa memperbarui semua path yang merujuknya.
- Jangan menyimpan APK hasil build, cache Gradle, atau kredensial ke Git.
- Uji website dan workflow APK setelah perubahan struktur.
