# ELVANO STATION

Repository resmi untuk website Elvano Station, aplikasi Android Billing, dan backend Supabase.

- Website: https://cimuls.github.io/main/
- Repository: https://github.com/Cimuls/main
- Branch produksi: `main`
- Slogan: **Play, Connect, Repeat.**

## Peta struktur

```text
.
├── index.html                 # Beranda GitHub Pages
├── booking.html               # Halaman booking
├── member.html                # Member Rewards
├── tournament.html            # Informasi turnamen
├── admin.html                 # Dashboard admin
├── assets/
│   ├── css/site.css           # CSS halaman pendukung
│   ├── js/
│   │   ├── config.js          # Konfigurasi frontend
│   │   ├── supabase-client.js # Inisialisasi Supabase
│   │   └── pages/             # JavaScript tiap halaman
│   └── images/                # Logo, maskot, poster
├── app/                       # Proyek Android Billing
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/index.html  # UI billing di APK
│       └── java/              # Kode native Android
├── supabase/
│   ├── schema.sql
│   └── migrations/
├── docs/                      # Dokumentasi teknis
├── archive/legacy/            # Script lama yang tidak aktif
├── .github/workflows/         # Build APK otomatis
├── build.gradle               # Gradle root
├── settings.gradle
└── gradle.properties
```

## Website dan GitHub Pages

GitHub Pages tetap menggunakan root repository sebagai sumber publik. File HTML halaman utama dan halaman tambahan sengaja tetap di root agar URL yang sudah dibagikan tidak berubah.

CSS, JavaScript, dan gambar pendukung dikelompokkan di dalam `assets/`. Path halaman telah diarahkan ke lokasi baru.

## Android Billing

Proyek Android berada di `app/`. File `app/src/main/assets/index.html` adalah halaman billing khusus Android WebView, bukan halaman website publik.

Build APK: buka **Actions** → **Build ELVANO STATION Billing APK**. Artifact bernama `ELVANO-STATION-BILLING-APK`.

Gradle root tetap di root karena Android Gradle Plugin dan workflow mengharapkan konfigurasi tersebut di sana.

## Supabase dan keamanan

- `assets/js/config.js` hanya berisi URL project dan publishable/anon key.
- `supabase/schema.sql` berisi skema awal.
- `supabase/migrations/` berisi perubahan database berurutan.

Jangan pernah commit `service_role` key, password, access token, atau kredensial privat. Audit Row Level Security (RLS) untuk seluruh tabel yang diakses dari browser.

## Aturan pemeliharaan

1. Jangan mengubah nama/lokasi file tanpa memperbarui seluruh referensi.
2. Jangan mencampur UI billing Android dengan website publik.
3. Tambahkan perubahan skema sebagai migration baru.
4. Jangan commit APK, AAB, cache Gradle, atau file lokal.
5. Setelah mengubah website, periksa URL GitHub Pages.
6. Setelah mengubah Android, jalankan workflow build APK.
7. Gunakan nama file huruf kecil dan tanda hubung.

Lihat [panduan struktur repository](docs/REPOSITORY-STRUCTURE.md).
