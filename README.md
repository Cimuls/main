# ELVANO STATION

Repository utama untuk website resmi **Elvano Station** dan proyek pendukung **Elvano Station Billing Android**.

- **Website:** https://cimuls.github.io/main/
- **Repository:** https://github.com/Cimuls/main
- **Branch produksi:** `main`
- **Bahasa utama:** HTML, CSS, JavaScript, SQL, dan konfigurasi Android Gradle.

## Isi repository

Repository ini menampung dua bagian yang berbeda:

1. **Website publik Elvano Station** — halaman utama, booking, member, turnamen, aset visual, dan integrasi Supabase.
2. **Aplikasi Android Billing** — proyek Android WebView yang membungkus halaman billing lokal dan dibangun melalui GitHub Actions.

## Struktur folder

```text
.
├── index.html                 # Beranda website (entry point GitHub Pages)
├── style.css                  # Gaya halaman pendukung
├── script.js                  # JavaScript halaman pendukung
├── config.js                  # Konfigurasi frontend Supabase & WhatsApp
├── supabase-client.js         # Inisialisasi Supabase browser
├── booking.html / booking.js  # Halaman dan logika booking
├── member.html / member.js    # Halaman dan logika member
├── tournament.html            # Informasi turnamen
├── admin.html / admin.js      # Dashboard admin
├── assets/                    # Logo, maskot, poster, dan gambar website
├── supabase/
│   ├── schema.sql             # Struktur database
│   └── migrations/            # Perubahan database bertahap
├── app/                       # Modul Android Billing
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/index.html  # HTML billing yang dimuat aplikasi Android
│       └── java/              # Kode native Android
├── .github/workflows/         # Otomatisasi build APK
├── docs/                      # Dokumentasi teknis repository
├── build.gradle               # Konfigurasi Gradle tingkat proyek
├── settings.gradle            # Daftar modul Gradle
└── gradle.properties          # Properti Gradle
```

## Website

GitHub Pages menggunakan folder root sebagai sumber publik. Karena itu, `index.html`, halaman HTML pendukung, file CSS/JavaScript yang dipanggil halaman, serta folder `assets/` saat ini sengaja dipertahankan pada lokasi yang kompatibel.

| Halaman | File |
|---|---|
| Beranda | `index.html` |
| Booking | `booking.html` + `booking.js` |
| Member Rewards | `member.html` + `member.js` |
| Turnamen | `tournament.html` |
| Admin | `admin.html` + `admin.js` |

## Android Billing

Aplikasi Android berada di folder `app/`. File `app/src/main/assets/index.html` adalah halaman billing yang dibundel ke dalam APK; file ini **bukan** beranda website.

Build otomatis tersedia melalui tab **Actions** → **Build ELVANO STATION Billing APK**. Hasil build diunggah sebagai artifact bernama `ELVANO-STATION-BILLING-APK`.

## Supabase

- `config.js` menyimpan URL project dan publishable/anon key untuk penggunaan browser.
- `supabase/schema.sql` adalah skema database dasar.
- `supabase/migrations/` berisi perubahan skema secara berurutan.

Jangan pernah memasukkan `service_role` key, password, token pribadi, atau rahasia server ke file frontend maupun repository publik. Publishable/anon key memang digunakan di browser, tetapi akses data tetap wajib dilindungi dengan Row Level Security (RLS).

## Aturan kontribusi dan pemeliharaan

1. Jangan menghapus atau memindahkan file yang dipanggil oleh HTML, workflow, atau konfigurasi sebelum semua referensinya diperbarui dan diuji.
2. Gunakan nama file huruf kecil dengan tanda hubung, misalnya `logo-header.png`.
3. Simpan gambar dan identitas visual di `assets/`.
4. Simpan dokumentasi teknis di `docs/`.
5. Simpan perubahan database baru sebagai migration baru; hindari mengubah migration lama yang sudah diterapkan.
6. Jangan commit hasil build, cache, file lokal editor, atau kredensial.
7. Setelah perubahan website, periksa https://cimuls.github.io/main/. Setelah perubahan Android, jalankan workflow build APK.

## Catatan penting

Ada dua file bernama `index.html` dengan tujuan berbeda:
- `/index.html` — website publik Elvano Station.
- `/app/src/main/assets/index.html` — antarmuka billing di dalam aplikasi Android.

Keduanya harus dipelihara secara terpisah.
