# Audit Navigasi & Struktur Website Elvano Station

## Peta halaman kanonis
| Halaman | URL | Fungsi |
|---|---|---|
| Beranda | `index.html` | Profil arena, harga, fasilitas, jam operasional, lokasi |
| Home Rental | `index.html#home-rental` | Paket sewa bawa pulang |
| Booking | `booking.html` | Form permintaan booking dan konfirmasi WhatsApp |
| Turnamen | `tournament.html` | Informasi event dan pendaftaran |
| Loyalty Card | `member.html` | Informasi dan akses program member |
| Admin | `admin.html` | Panel internal, tidak ditampilkan di navigasi publik |

## Perubahan
- Booking dan Loyalty Card pada navigasi beranda diarahkan ke halaman mandiri sebagai URL kanonis.
- CTA booking beranda diarahkan ke `booking.html`.
- Halaman mandiri Booking, Member, Admin, dan Turnamen memakai navigasi publik yang konsisten.
- Home Rental dapat dibuka langsung melalui `index.html#home-rental`.
- Admin tetap tidak ditampilkan sebagai tautan publik.
- Nama file root dipertahankan agar URL GitHub Pages dan proyek Android tidak berubah.

## Catatan teknis untuk tahap berikutnya
- `index.html` masih menyimpan view booking/member/admin/turnamen lama dan demo `localStorage`. View tidak dihapus agar tidak menghilangkan kode atau data sebelum migrasi; navigasi publik tidak lagi mengarah ke view tersebut.
- Booking mandiri dan panel admin memakai Supabase. Penyatuan data dan pemeriksaan kebijakan RLS perlu tahap tersendiri.
- `member.html` masih menggunakan konsep poin digital, sedangkan program pelanggan yang ditetapkan adalah Loyalty Card 20 stempel. Konten perlu diselaraskan sebelum reward digital diaktifkan.
- Jangan menghapus view lama sebelum memeriksa pemanggilan fungsi, ID DOM, dan data lokal.
- Pertahankan `app/`, file Gradle, dan workflow APK saat mengubah website.
