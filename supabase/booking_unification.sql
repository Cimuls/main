-- ELVANO STATION: satukan data booking dan pelanggan.
-- Jalankan SEKALI di Supabase SQL Editor setelah schema.sql.
-- Aman dijalankan ulang: memakai IF NOT EXISTS / CREATE OR REPLACE.

create table if not exists public.customers (
 id uuid primary key default gen_random_uuid(),
 name text not null,
 phone text not null,
 phone_normalized text not null unique,
 user_id uuid references auth.users(id) on delete set null,
 booking_count integer not null default 0,
 created_at timestamptz not null default now(),
 updated_at timestamptz not null default now()
);

alter table public.bookings
 add column if not exists customer_id uuid references public.customers(id) on delete set null;

-- Satukan booking lama berdasarkan nomor telepon yang dinormalisasi.
insert into public.customers(name, phone, phone_normalized, booking_count, created_at, updated_at)
select distinct on (regexp_replace(phone, '[^0-9]', '', 'g'))
 customer_name, phone, regexp_replace(phone, '[^0-9]', '', 'g'),
 count(*) over (partition by regexp_replace(phone, '[^0-9]', '', 'g')),
 min(created_at) over (partition by regexp_replace(phone, '[^0-9]', '', 'g')),
 max(created_at) over (partition by regexp_replace(phone, '[^0-9]', '', 'g'))
from public.bookings
where regexp_replace(phone, '[^0-9]', '', 'g') <> ''
order by regexp_replace(phone, '[^0-9]', '', 'g'), created_at desc
on conflict (phone_normalized) do update
 set booking_count=excluded.booking_count, updated_at=excluded.updated_at;

update public.bookings b
set customer_id=c.id
from public.customers c
where c.phone_normalized=regexp_replace(b.phone, '[^0-9]', '', 'g')
 and b.customer_id is null;

create or replace function public.sync_booking_customer()
returns trigger
language plpgsql
security definer
set search_path=public
as $$
declare normalized_phone text;
begin
 normalized_phone := regexp_replace(coalesce(new.phone,''), '[^0-9]', '', 'g');
 if normalized_phone = '' then
   raise exception 'Nomor WhatsApp tidak valid';
 end if;
 insert into public.customers(name, phone, phone_normalized, user_id, booking_count)
 values(new.customer_name, new.phone, normalized_phone, new.user_id, 1)
 on conflict(phone_normalized) do update
 set name=excluded.name,
     phone=excluded.phone,
     user_id=coalesce(excluded.user_id, public.customers.user_id),
     booking_count=public.customers.booking_count+1,
     updated_at=now()
 returning id into new.customer_id;
 return new;
end;
$$;

drop trigger if exists booking_customer_sync on public.bookings;
create trigger booking_customer_sync
before insert on public.bookings
for each row execute function public.sync_booking_customer();

alter table public.customers enable row level security;
drop policy if exists "admin read customers" on public.customers;
create policy "admin read customers" on public.customers
for select using (public.is_admin());
drop policy if exists "admin manage customers" on public.customers;
create policy "admin manage customers" on public.customers
for all using (public.is_admin()) with check (public.is_admin());

-- Jangan berikan SELECT publik ke tabel customers. Nomor telepon hanya terlihat oleh admin.
