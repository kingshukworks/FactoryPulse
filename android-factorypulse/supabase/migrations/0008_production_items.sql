-- v1.4.2: End-of-day production sheet for Hot Press sections.
-- Each row is one line of the day's production table:
-- Sl. no (order), Size (L x W), Thickness, Pcs, Sqft (computed), Glue line, N.A, Product name.
-- Glue line and N.A move out of per-lot entries into this sheet.

create table if not exists production_items (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  entry_id uuid not null references production_entries(id) on delete cascade,
  size_length double precision,
  size_width double precision,
  thickness_mm integer,
  pcs integer not null default 0 check (pcs >= 0),
  glue_line text,
  na_value text,
  product_name text,
  created_by uuid not null default auth.uid() references auth.users(id),
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);

create index if not exists items_entry on production_items (entry_id);

alter table production_items enable row level security;

create policy "read items" on production_items for select using (factory_id = current_factory_id());

create policy "insert items" on production_items for insert with check (
  factory_id = current_factory_id()
  and created_by = auth.uid()
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "update items" on production_items for update to authenticated
using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "delete items" on production_items for delete using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);
