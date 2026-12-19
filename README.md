# Elvano Station Website – Advanced Starter

Website statis responsif untuk GitHub Pages dengan halaman publik, booking + WhatsApp, portal member opsional, halaman event, dashboard admin, dan skema Supabase.

## Isi paket
- `index.html` – website utama, harga rental dan sewa bawa pulang.
- `booking.html` – formulir smart booking, estimasi, penyimpanan ke Supabase (jika dikonfigurasi), lalu WhatsApp.
- `member.html` – login/daftar member opsional dan ringkasan poin.
- `tournament.html` – halaman informasi event.
- `admin.html` – login dashboard, ringkasan booking/member, perubahan status booking.
- `supabase/schema.sql` – tabel, trigger profil, dan Row Level Security.
- `config.js` – tempat URL Supabase, anon key, dan nomor WhatsApp.
- `assets/poster-elvano.jpg` – aset poster dari paket website sebelumnya.

## 1. Jalankan tanpa backend
Ekstrak ZIP, buka `index.html` lewat browser atau Acode Preview. Booking tetap bisa diarahkan ke WhatsApp, tetapi tidak disimpan ke database.

## 2. Aktifkan database Supabase
1. Buat project Supabase.
2. Buka SQL Editor, jalankan seluruh `supabase/schema.sql`.
3. Buka `config.js`, isi `supabaseUrl`, `supabaseAnonKey` (anon/publishable key), dan nomor WhatsApp. Jangan gunakan `service_role` key di website.
4. Buat akun melalui halaman Member atau Supabase Authentication.
5. Jadikan akun owner: buka SQL Editor dan jalankan perintah UPDATE di bagian akhir schema, ganti email dengan email akun owner.
6. Login melalui `admin.html`. Untuk staff, owner dapat mengubah `profiles.role` menjadi `staff`.

## 3. Deploy GitHub Pages
Upload isi folder ini ke root repository `elvano-station-website` (bukan folder pembungkusnya), commit ke branch `main`, lalu aktifkan Settings → Pages → Deploy from branch → `main` → `/ (root)`.

## Catatan penting sebelum dipublikasikan
- Nomor WhatsApp diset sesuai nomor yang sebelumnya dipakai pada website Elvano: `6281220262827`. Pastikan nomor ini masih benar.
- Tautan Google Maps lama dipertahankan; uji kembali pin lokasi.
- Harga sewa bawa pulang di halaman utama mengikuti daftar terakhir yang disepakati: PS3 45/75 ribu; PS3+TV 70/120 ribu; PS4 70/125 ribu; PS4+TV 90/160 ribu untuk 12/24 jam.
- Tidak ada pembayaran online, sinkronisasi Elvano Billing, atau ketersediaan unit real-time. Booking adalah permintaan dan baru sah setelah operator mengonfirmasi.
- Untuk sewa bawa pulang, pemeriksaan KTP dilakukan langsung saat serah terima. Jangan mengumpulkan foto atau nomor KTP di website.
- Dashboard ini adalah fondasi operasional awal. Pengelolaan harga/konten penuh masih dilakukan dari Supabase Table Editor; jangan memberi akses admin kepada pelanggan.
- Kebijakan RLS adalah lapisan keamanan utama. Uji dengan akun customer dan admin sebelum website digunakan publik.

## Struktur
```
index.html / booking.html / member.html / tournament.html / admin.html
style.css / script.js / config.js / supabase-client.js
booking.js / member.js / admin.js
assets/ poster-elvano.jpg
supabase/ schema.sql
```
