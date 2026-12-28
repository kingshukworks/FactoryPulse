-- v2.0.5: Manageable product categories; auto-generated EOD rows refreshable.

-- 1. Categories for the product catalog (owner/admins manage; everyone reads).
create table if not exists product_categories (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  name text not null,
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);

create index if not exists product_categories_factory on product_categories (factory_id, name);

alter table product_categories enable row level security;

create policy "read product categories" on product_categories for select
using (factory_id = current_factory_id());

create policy "insert product categories" on product_categories for insert with check (
  factory_id = current_factory_id() and is_manager()
);

create policy "update product categories" on product_categories for update to authenticated
using (factory_id = current_factory_id() and is_manager());

create policy "delete product categories" on product_categories for delete using (
  factory_id = current_factory_id() and is_manager()
);

-- Seed the two starting categories for every factory (once).
insert into product_categories (factory_id, name, client_id)
select f.id, c.name, gen_random_uuid()::text
from factories f
cross join (values ('Plywood'), ('Blockboard')) as c(name)
where not exists (select 1 from product_categories pc where pc.factory_id = f.id);

-- 2. Mark EOD rows built automatically from lots, so regenerating can refresh them.
alter table production_items add column if not exists auto_generated boolean not null default false;
