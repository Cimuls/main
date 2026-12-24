# Panduan Struktur Repository

## Prinsip utama

Repository memiliki tiga sistem: website publik, aplikasi Android Billing, dan backend Supabase. Masing-masing dipisahkan berdasarkan tanggung jawabnya.

## 1. Website publik

GitHub Pages menggunakan root repository. Untuk mempertahankan URL yang sudah digunakan, file HTML berikut tetap di root:

| Halaman | File |
|---|---|
| Beranda | `index.html` |
| Booking | `booking.html` |
| Member Rewards | `member.html` |
| Turnamen | `tournament.html` |
| Admin | `admin.html` |

Aset pendukung:
- `assets/css/` — stylesheet.
- `assets/js/` — konfigurasi frontend dan inisialisasi library.
- `assets/js/pages/` — JavaScript khusus tiap halaman.
- `assets/images/` — logo, maskot, dan poster.

## 2. Android Billing

Semua kode Android berada di `app/`:
- `app/build.gradle` — konfigurasi modul.
- `app/src/main/AndroidManifest.xml` — deklarasi aplikasi.
- `app/src/main/assets/index.html` — UI billing lokal di APK.
- `app/src/main/java/id/elvano/station/billing/MainActivity.java` — Android WebView.

Konfigurasi Gradle tingkat proyek tetap di root: `build.gradle`, `settings.gradle`, dan `gradle.properties`.

Workflow build ada di `.github/workflows/build-apk.yml`.

## 3. Supabase

- `supabase/schema.sql` — skema awal database.
- `supabase/migrations/` — migration bertanggal dan berurutan.

Jangan mengedit migration lama yang sudah diterapkan. Buat migration baru untuk perubahan berikutnya.

## 4. Dokumentasi dan arsip

- `docs/` — dokumentasi aktif.
- `archive/legacy/` — kode lama yang dipertahankan untuk referensi, tetapi tidak dipanggil website.

## 5. Aturan aman

- Jangan memindahkan HTML dari root tanpa memperbarui sumber GitHub Pages dan seluruh URL.
- Jangan mencampur UI billing Android dengan website publik.
- Perbarui path relatif setiap kali aset dipindahkan.
- Jangan menghapus aset sebelum semua referensi diperiksa.
- Jangan commit rahasia, hasil build, cache, atau file lokal.
- Uji GitHub Pages dan workflow APK setelah restrukturisasi.
