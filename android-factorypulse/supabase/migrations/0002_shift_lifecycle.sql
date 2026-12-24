-- Shift lifecycle: entries open as a plan, lots accumulate, finalized at shift end
alter table production_entries add column if not exists status text not null default 'open';
alter table production_entries add column if not exists finalized_at timestamptz;
alter table production_entries drop constraint if exists entries_status_check;
alter table production_entries add constraint entries_status_check check (status in ('open', 'finalized'));

create table if not exists lots (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  entry_id uuid not null references production_entries(id) on delete cascade,
  lot_number text not null default '',
  total_qty integer not null check (total_qty > 0),
  good_qty integer not null check (good_qty >= 0),
  rejected_qty integer not null check (rejected_qty >= 0),
  check (good_qty + rejected_qty = total_qty),
  created_by uuid not null default auth.uid() references auth.users(id),
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);
create index if not exists lots_entry on lots (entry_id);

create or replace function is_owner() returns boolean
language sql stable set search_path = public as $$
  select exists (select 1 from profiles where id = auth.uid() and role = 'owner')
$$;

-- Entry edits: creator or owner, while the factory matches
create policy "update entries" on production_entries for update to authenticated
using (factory_id = current_factory_id() and (created_by = auth.uid() or is_owner()))
with check (factory_id = current_factory_id() and (created_by = auth.uid() or is_owner()));

-- Finalized entries are locked; only the owner can reopen them
create or replace function enforce_entry_lifecycle() returns trigger
language plpgsql set search_path = public as $$
begin
  if old.status = 'finalized' then
    if new.status = 'open' then
      if not is_owner() then
        raise exception 'ONLY_OWNER_CAN_REOPEN';
      end if;
    else
      raise exception 'ENTRY_FINALIZED';
    end if;
  end if;
  return new;
end $$;
drop trigger if exists entries_lifecycle on production_entries;
create trigger entries_lifecycle before update on production_entries
for each row execute function enforce_entry_lifecycle();

alter table lots enable row level security;

create policy "read lots" on lots for select using (factory_id = current_factory_id());
create policy "insert lots" on lots for insert with check (
  factory_id = current_factory_id()
  and created_by = auth.uid()
  and exists (select 1 from production_entries e where e.id = entry_id and e.status = 'open')
);
create policy "update lots" on lots for update to authenticated
using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_owner())
  and exists (select 1 from production_entries e where e.id = entry_id and e.status = 'open')
);
create policy "delete lots" on lots for delete using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_owner())
  and exists (select 1 from production_entries e where e.id = entry_id and e.status = 'open')
);
