# Alur Data Booking Elvano Station

## Satu sumber data
Supabase menjadi sumber data bersama untuk halaman Booking dan Dashboard Admin.

- Form booking memasukkan data ke `public.bookings`.
- Trigger database mencocokkan nomor WhatsApp yang sudah dinormalisasi dan membuat/memperbarui satu baris di `public.customers`.
- Booking menyimpan relasi `customer_id`, sehingga beberapa booking dari nomor yang sama terhubung ke pelanggan yang sama.
- Dashboard admin membaca booking, daftar pelanggan, dan jumlah member dari Supabase.
- Status booking hanya dapat diubah oleh akun dengan role `staff` atau `owner`.

## Aktivasi wajib
1. Pastikan `supabase/schema.sql` sudah pernah dijalankan.
2. Buka Supabase Dashboard → SQL Editor.
3. Jalankan seluruh isi `supabase/booking_unification.sql` satu kali.
4. Pastikan akun admin memiliki role `owner` atau `staff` di `public.profiles`.
5. Uji satu booking baru menggunakan nomor WhatsApp yang valid, lalu periksa booking dan pelanggan di `/admin.html`.

## Catatan keamanan dan batasan
- Kunci frontend adalah publishable/anon key; jangan pernah memasukkan service_role key ke website.
- Pengunjung boleh membuat booking, tetapi tidak dapat membaca daftar pelanggan.
- Nomor WhatsApp pelanggan hanya dapat dibaca akun admin.
- Jika penyimpanan database gagal, halaman tetap menyediakan tombol WhatsApp dan menyatakan dengan jelas bahwa booking belum masuk dashboard.
- Data member dan program Loyalty Card 20 stempel belum otomatis disatukan dengan data pelanggan. Penyatuan itu perlu aturan terpisah agar stempel tidak diberikan hanya karena booking online.
