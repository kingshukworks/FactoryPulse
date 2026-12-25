-- v1.5: Fixed three departments (Hot Press, Finishing, Dispatch), a Hot Press
-- finalize gate, and the Finishing workflow (pull from Hot Press stock, first
-- and final checking reports, ready finished goods into final inventory).

-- 1. Every factory gets the three fixed departments. Existing departments with
-- the same name (any casing/spacing) become the fixed one, keeping their rows.
update departments d set section = v.section
from (values ('Hot Press','hot_press'),('Finishing','finishing'),('Dispatch','dispatch')) as v(name, section)
where lower(btrim(d.name)) = lower(v.name);

insert into departments (factory_id, name, section)
select f.id, v.name, v.section
from factories f
cross join (values ('Hot Press','hot_press'),('Finishing','finishing'),('Dispatch','dispatch')) as v(name, section)
where not exists (
  select 1 from departments d where d.factory_id = f.id and d.section = v.section
)
on conflict (factory_id, name) do update set section = excluded.section;

-- 2. Remove every other department (and its entries/lots/items by cascade).
delete from departments where section not in ('hot_press','finishing','dispatch');

-- 3. A Hot Press entry cannot be finalized before its end-of-day items exist.
create or replace function public.require_hp_items_finalized() returns trigger as $$
begin
  if new.status = 'finalized' and coalesce(old.status, 'open') <> 'finalized' then
    perform 1 from departments d where d.id = new.department_id and d.section = 'hot_press';
    if found and not exists (select 1 from production_items i where i.entry_id = new.id) then
      raise exception 'FINALIZE_BLOCKED: enter the end-of-day production items before finalizing';
    end if;
  end if;
  return new;
end $$ language plpgsql;

drop trigger if exists require_hp_items on production_entries;
create trigger require_hp_items before update on production_entries
  for each row execute function public.require_hp_items_finalized();

-- 4. Finishing batches: pulls from Hot Press stock plus the two check reports.
create table if not exists finishing_batches (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  entry_id uuid not null references production_entries(id) on delete cascade,
  source_item_id uuid references production_items(id) on delete set null,
  product_name text not null default '',
  thickness_mm integer,
  size_length double precision,
  size_width double precision,
  production_date text,
  qty_pulled integer not null check (qty_pulled > 0),
  bocket_pcs integer check (bocket_pcs >= 0),
  check_thickness text,
  pending_process integer check (pending_process >= 0),
  ready_dispatch integer check (ready_dispatch >= 0),
  repairing_b integer check (repairing_b >= 0),
  created_by uuid not null default auth.uid() references auth.users(id),
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);

create index if not exists batches_entry on finishing_batches (entry_id);

alter table finishing_batches enable row level security;

create policy "read batches" on finishing_batches for select using (factory_id = current_factory_id());

create policy "insert batches" on finishing_batches for insert with check (
  factory_id = current_factory_id()
  and created_by = auth.uid()
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "update batches" on finishing_batches for update to authenticated
using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "delete batches" on finishing_batches for delete using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);
