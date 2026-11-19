-- Ruka: jalankan sekali di Supabase SQL Editor.
-- Sebelumnya: Auth > Providers > Email, matikan "Confirm email" selama dev/demo.

create extension if not exists btree_gist;

-- PROFILES: dibuat otomatis oleh trigger saat signUp
create table profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null,
  nim text,
  role text not null default 'mahasiswa' check (role in ('mahasiswa','pengelola')),
  avatar_url text,
  created_at timestamptz default now()
);

create or replace function handle_new_user() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  insert into profiles (id, full_name, nim)
  values (new.id, new.raw_user_meta_data->>'full_name', new.raw_user_meta_data->>'nim');
  return new;
end; $$;

create trigger on_auth_user_created after insert on auth.users
  for each row execute function handle_new_user();

create or replace function is_pengelola() returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from profiles where id = auth.uid() and role = 'pengelola');
$$;

-- ROOMS
create table rooms (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  building text not null,
  capacity int not null check (capacity > 0),
  facilities text,
  photo_url text,
  created_by uuid references profiles(id),
  created_at timestamptz default now()
);

-- BOOKINGS
create table bookings (
  id uuid primary key default gen_random_uuid(),
  room_id uuid not null references rooms(id) on delete cascade,
  user_id uuid not null references profiles(id) on delete cascade default auth.uid(),
  booking_date date not null,
  start_time time not null,
  end_time time not null check (end_time > start_time),
  purpose text not null,
  status text not null default 'pending' check (status in ('pending','approved','rejected')),
  review_note text,
  reviewed_by uuid references profiles(id),
  created_at timestamptz default now(),
  -- cegah double booking: dua booking approved di ruang yang sama tidak boleh overlap
  exclude using gist (
    room_id with =,
    tsrange(booking_date + start_time, booking_date + end_time) with &&
  ) where (status = 'approved')
);

-- REPORTS
create table reports (
  id uuid primary key default gen_random_uuid(),
  room_id uuid not null references rooms(id) on delete cascade,
  user_id uuid not null references profiles(id) on delete cascade default auth.uid(),
  title text not null,
  description text not null,
  photo_url text,
  status text not null default 'open' check (status in ('open','in_progress','resolved')),
  created_at timestamptz default now()
);

alter table profiles enable row level security;
alter table rooms    enable row level security;
alter table bookings enable row level security;
alter table reports  enable row level security;

create policy "profiles read"   on profiles for select to authenticated using (true);
create policy "profiles update" on profiles for update to authenticated using (id = auth.uid());
-- role cuma boleh diubah lewat dashboard, bukan dari app
revoke update on profiles from anon, authenticated;
grant update (full_name, nim, avatar_url) on profiles to authenticated;

create policy "rooms read"   on rooms for select to authenticated using (true);
create policy "rooms insert" on rooms for insert to authenticated with check (is_pengelola());
create policy "rooms update" on rooms for update to authenticated using (is_pengelola());
create policy "rooms delete" on rooms for delete to authenticated using (is_pengelola());

-- semua user login bisa lihat booking (untuk cek jadwal); detail sensitif tidak ada di tabel ini
create policy "bookings read"   on bookings for select to authenticated using (true);
create policy "bookings insert" on bookings for insert to authenticated
  with check (user_id = auth.uid() and status = 'pending' and reviewed_by is null and review_note is null);
create policy "bookings review" on bookings for update to authenticated using (is_pengelola());

create policy "reports read"   on reports for select to authenticated using (user_id = auth.uid() or is_pengelola());
create policy "reports insert" on reports for insert to authenticated with check (user_id = auth.uid() and status = 'open');
create policy "reports update" on reports for update to authenticated using (is_pengelola());

-- user yang daftar sebelum trigger ada belum punya baris profiles
insert into profiles (id, full_name, nim)
select id, coalesce(raw_user_meta_data->>'full_name', email), raw_user_meta_data->>'nim' from auth.users
on conflict (id) do nothing;

-- STORAGE
insert into storage.buckets (id, name, public) values
  ('room-photos', 'room-photos', true),
  ('avatars', 'avatars', true),
  ('report-photos', 'report-photos', true)
on conflict (id) do nothing;

create policy "room photos upload" on storage.objects for insert to authenticated
  with check (bucket_id = 'room-photos' and is_pengelola());

create policy "avatars upload" on storage.objects for insert to authenticated
  with check (bucket_id = 'avatars' and (storage.foldername(name))[1] = auth.uid()::text);
-- upsert avatar butuh update + select juga
create policy "avatars update" on storage.objects for update to authenticated
  using (bucket_id = 'avatars' and (storage.foldername(name))[1] = auth.uid()::text);
create policy "avatars select" on storage.objects for select to authenticated
  using (bucket_id = 'avatars' and (storage.foldername(name))[1] = auth.uid()::text);

create policy "report photos upload" on storage.objects for insert to authenticated
  with check (bucket_id = 'report-photos' and (storage.foldername(name))[1] = auth.uid()::text);
