# ELVANO STATION BILLING — Android APK

Project Android WebView yang membungkus HTML billing asli sebagai aplikasi Android.

## Build APK otomatis di GitHub

1. Upload seluruh isi folder project ini ke repository GitHub.
2. Buka tab **Actions**.
3. Pilih **Build ELVANO STATION BILLING APK**.
4. Tekan **Run workflow** jika workflow belum berjalan otomatis.
5. Setelah selesai, buka hasil workflow dan unduh artifact `ELVANO-STATION-BILLING-APK`.
6. Ekstrak ZIP artifact, lalu instal `app-debug.apk` di Android.

## Catatan
- Aplikasi memuat HTML dari aset lokal Android.
- JavaScript dan DOM Storage aktif agar timer serta penyimpanan lokal HTML bekerja.
- Halaman HTML saat ini memakai Tailwind CDN dan Google Fonts; koneksi internet diperlukan untuk memuat dependensi tampilan tersebut.
- Data browser disimpan lokal pada perangkat. Data tidak otomatis tersinkron antar-HP.
- APK debug cocok untuk instalasi internal. Distribusi publik memerlukan APK release yang ditandatangani.
