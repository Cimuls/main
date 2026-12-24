-- Elvano Station: database hardening + member provisioning
-- Apply AFTER the initial supabase/schema.sql, from Supabase SQL Editor.
-- Safe to re-run: policies are dropped before recreation; functions/triggers are replaced.

-- 1) Provision one member record for every newly registered auth user.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public, pg_temp
as $$
declare
  v_display_name text;
begin
  v_display_name := coalesce(
    nullif(trim(new.raw_user_meta_data ->> 'display_name'), ''),
    nullif(split_part(coalesce(new.email, ''), '@', 1), ''),
    'Player'
  );

  insert into public.profiles (id, display_name)
  values (new.id, v_display_name)
  on conflict (id) do nothing;

  insert into public.members (user_id, display_name, member_code)
  values (
    new.id,
    v_display_name,
    'EV' || upper(substr(replace(new.id::text, '-', ''), 1, 12))
  )
  on conflict (user_id) do update
    set display_name = coalesce(nullif(public.members.display_name, ''), excluded.display_name);

  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
after insert on auth.users
for each row execute function public.handle_new_user();

-- 2) Backfill profiles and members for accounts created before this migration.
insert into public.profiles (id, display_name)
select
  u.id,
  coalesce(
    nullif(trim(u.raw_user_meta_data ->> 'display_name'), ''),
    nullif(split_part(coalesce(u.email, ''), '@', 1), ''),
    'Player'
  )
from auth.users u
on conflict (id) do nothing;

insert into public.members (user_id, display_name, member_code)
select
  u.id,
  coalesce(
    nullif(trim(u.raw_user_meta_data ->> 'display_name'), ''),
    nullif(split_part(coalesce(u.email, ''), '@', 1), ''),
    'Player'
  ),
  'EV' || upper(substr(replace(u.id::text, '-', ''), 1, 12))
from auth.users u
on conflict (user_id) do nothing;

-- 3) A public booking may only be created as pending.
-- A customer cannot submit a booking as already confirmed/completed.
drop policy if exists "guest create booking" on public.bookings;
create policy "guest create booking"
on public.bookings
for insert
to anon, authenticated
with check (
  status = 'pending'
  and (user_id is null or user_id = auth.uid())
);

-- 4) Public event registrations must also start pending and cannot impersonate
-- another authenticated account.
drop policy if exists "public event registration insert" on public.event_registrations;
create policy "public event registration insert"
on public.event_registrations
for insert
to anon, authenticated
with check (
  status = 'pending'
  and (user_id is null or user_id = auth.uid())
);

-- 5) Prevent direct editing of member balances and ledger rows.
-- Staff/owner can read these records; balance changes must use the RPC below.
drop policy if exists "admin manage members" on public.members;
drop policy if exists "admin read members" on public.members;
create policy "admin read members"
on public.members
for select
to authenticated
using (public.is_admin());

drop policy if exists "admin manage ledger" on public.points_ledger;
drop policy if exists "admin read ledger" on public.points_ledger;
create policy "admin read ledger"
on public.points_ledger
for select
to authenticated
using (public.is_admin());

-- Table privileges complement RLS; no client-side direct writes to balances/ledger.
revoke insert, update, delete on public.members from anon, authenticated;
grant select on public.members to authenticated;
revoke insert, update, delete on public.points_ledger from anon, authenticated;
grant select on public.points_ledger to authenticated;

-- 6) Atomic points adjustment: updates balance and appends immutable ledger entry
-- in one transaction. Staff/owner may award or redeem points, but cannot make
-- a balance negative. The frontend should call this via supabase.rpc().
create or replace function public.adjust_member_points(
  p_member_id uuid,
  p_points_change integer,
  p_reason text
)
returns integer
language plpgsql
security definer
set search_path = public, pg_temp
as $$
declare
  v_new_balance integer;
begin
  if auth.uid() is null or not public.is_admin() then
    raise exception 'Not authorized';
  end if;

  if p_member_id is null or p_points_change is null or p_points_change = 0 then
    raise exception 'Member and non-zero points change are required';
  end if;

  if p_reason is null or length(trim(p_reason)) = 0 then
    raise exception 'Reason is required';
  end if;

  update public.members
  set points = points + p_points_change
  where id = p_member_id
    and active = true
    and points + p_points_change >= 0
  returning points into v_new_balance;

  if not found then
    raise exception 'Member not found, inactive, or insufficient points';
  end if;

  insert into public.points_ledger (
    member_id, points_change, reason, created_by
  )
  values (
    p_member_id, p_points_change, trim(p_reason), auth.uid()
  );

  return v_new_balance;
end;
$$;

revoke all on function public.adjust_member_points(uuid, integer, text) from public, anon;
grant execute on function public.adjust_member_points(uuid, integer, text) to authenticated;

-- Trigger function is invoked by the auth.users trigger, not by browser clients.
revoke all on function public.handle_new_user() from public, anon, authenticated;

-- 7) Ensure the booking UI's authenticated admin can read/update bookings,
-- while anonymous visitors can only insert. RLS policies remain the authority.
grant insert on public.bookings to anon, authenticated;
grant select, update, delete on public.bookings to authenticated;
