-- v2.0: Dispatch workflow. Finishing assigns lot numbers to pulled batches;
-- Dispatch records dispatches against those lots; final inventory
-- = sum(ready_dispatch) - sum(dispatched).

-- 1. Lot numbers + notes on finishing batches, notes on lots (RF / reface).
alter table finishing_batches add column if not exists lot_no text;
alter table finishing_batches add column if not exists notes text;
alter table lots add column if not exists notes text;

-- 2. Dispatches recorded by the Dispatch department.
create table if not exists dispatches (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  entry_id uuid not null references production_entries(id) on delete cascade,
  lot_no text not null default '',
  product_name text not null default '',
  thickness_mm integer,
  size_length double precision,
  size_width double precision,
  qty integer not null check (qty > 0),
  consignee text,
  vehicle_no text,
  created_by uuid not null default auth.uid() references auth.users(id),
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);

create index if not exists dispatches_entry on dispatches (entry_id);
create index if not exists dispatches_lot on dispatches (factory_id, lot_no);

alter table dispatches enable row level security;

create policy "read dispatches" on dispatches for select
using (factory_id = current_factory_id());

create policy "insert dispatches" on dispatches for insert with check (
  factory_id = current_factory_id()
  and created_by = auth.uid()
  and exists (
    select 1 from production_entries e where e.id = entry_id
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "update dispatches" on dispatches for update to authenticated
using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "delete dispatches" on dispatches for delete using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);
