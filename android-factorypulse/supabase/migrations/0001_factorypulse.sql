-- FactoryPulse: factories, profiles, departments, production entries
create table if not exists factories (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  code text unique not null default upper(substr(md5(random()::text), 1, 6)),
  created_at timestamptz not null default now()
);

create table if not exists profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null,
  role text not null check (role in ('owner', 'supervisor')),
  factory_id uuid not null references factories(id) on delete cascade,
  created_at timestamptz not null default now()
);

create table if not exists departments (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  name text not null,
  is_demo boolean not null default false,
  created_at timestamptz not null default now(),
  unique (factory_id, name)
);

create table if not exists production_entries (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  created_by uuid not null references auth.users(id),
  department_id uuid not null references departments(id) on delete cascade,
  entry_date date not null,
  lot_number text not null default '',
  target_qty integer not null default 0,
  produced_qty integer not null default 0,
  rejected_qty integer not null default 0,
  downtime_minutes integer not null default 0,
  pending_qty integer not null default 0,
  notes text,
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);

create index if not exists entries_factory_date on production_entries (factory_id, entry_date);

create or replace function current_factory_id() returns uuid
language sql stable security definer set search_path = public as $$
  select factory_id from profiles where id = auth.uid()
$$;

create or replace function signup_profile(p_full_name text, p_role text, p_factory_name text default null, p_factory_code text default null)
returns uuid
language plpgsql security definer set search_path = public as $$
declare
  uid uuid := auth.uid();
  fid uuid;
begin
  if uid is null then
    raise exception 'NOT_AUTHENTICATED';
  end if;
  if p_role not in ('owner', 'supervisor') then
    raise exception 'BAD_ROLE';
  end if;
  if exists (select 1 from profiles where id = uid) then
    return (select factory_id from profiles where id = uid);
  end if;
  if p_role = 'owner' then
    insert into factories (name) values (coalesce(nullif(trim(p_factory_name), ''), 'My Factory'))
    returning id into fid;
  else
    select id into fid from factories where code = upper(coalesce(p_factory_code, ''));
    if fid is null then
      raise exception 'INVALID_FACTORY_CODE';
    end if;
  end if;
  insert into profiles (id, full_name, role, factory_id) values (uid, p_full_name, p_role, fid);
  return fid;
end $$;

grant execute on function signup_profile(text, text, text, text) to anon, authenticated;

alter table factories enable row level security;
alter table profiles enable row level security;
alter table departments enable row level security;
alter table production_entries enable row level security;

create policy "read own factory" on factories for select using (id = current_factory_id());

create policy "read own profile" on profiles for select using (id = auth.uid());
create policy "insert own profile" on profiles for insert with check (id = auth.uid());

create policy "read departments" on departments for select using (factory_id = current_factory_id());
create policy "insert departments" on departments for insert with check (factory_id = current_factory_id());
create policy "delete departments" on departments for delete using (factory_id = current_factory_id());

create policy "read entries" on production_entries for select using (factory_id = current_factory_id());
create policy "insert entries" on production_entries for insert with check (factory_id = current_factory_id() and created_by = auth.uid());
create policy "delete entries" on production_entries for delete using (factory_id = current_factory_id());
