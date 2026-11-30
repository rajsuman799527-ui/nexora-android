-- NEXORA backend (Supabase / Postgres). Run in the Supabase SQL editor.
create extension if not exists "pgcrypto";

create table public.profiles (
  id uuid primary key references auth.users on delete cascade,
  name text not null,
  role text,
  phone_use text[] default '{}',
  interests text[] default '{}',
  plan text not null default 'free' check (plan in ('free','pro','ultra')),
  created_at timestamptz default now()
);

create table public.worlds (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users on delete cascade,
  name text not null,
  icon text not null,
  accent bigint not null,
  packages text[] default '{}',
  layout jsonb default '{}',          -- widgets + grid arrangement
  memory jsonb default '{}',          -- World Memory (last task, notes, scroll state)
  sort_order int default 0,
  updated_at timestamptz default now()
);

create table public.automations (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users on delete cascade,
  world_id uuid not null references public.worlds on delete cascade,
  trigger_type text not null check (trigger_type in ('schedule','wifi','bluetooth','app_open')),
  trigger_value jsonb not null,
  enabled boolean default true
);

create table public.marketplace_worlds (
  id uuid primary key default gen_random_uuid(),
  creator_id uuid not null references auth.users,
  title text not null,
  category text not null,
  config jsonb not null,
  price_inr int default 0,
  downloads int default 0,
  created_at timestamptz default now()
);

alter table public.profiles enable row level security;
alter table public.worlds enable row level security;
alter table public.automations enable row level security;
alter table public.marketplace_worlds enable row level security;

create policy "own profile" on public.profiles for all using (auth.uid() = id) with check (auth.uid() = id);
create policy "own worlds" on public.worlds for all using (auth.uid() = user_id) with check (auth.uid() = user_id);
create policy "own automations" on public.automations for all using (auth.uid() = user_id) with check (auth.uid() = user_id);
create policy "market read" on public.marketplace_worlds for select using (true);
create policy "market write own" on public.marketplace_worlds for all using (auth.uid() = creator_id) with check (auth.uid() = creator_id);
