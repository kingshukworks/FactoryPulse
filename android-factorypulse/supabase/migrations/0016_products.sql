-- Product catalog: the product list offered in Hot Press forms.
-- Owner and admins manage it; every factory member reads it.
create table if not exists products (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  name text not null,
  category text not null default 'Plywood',
  is_demo boolean not null default false,
  client_id text not null unique,
  created_at timestamptz not null default now()
);

create index if not exists products_factory on products (factory_id, category, name);

alter table products enable row level security;

create policy "read products" on products for select
using (factory_id = current_factory_id());

create policy "insert products" on products for insert with check (
  factory_id = current_factory_id() and is_manager()
);

create policy "update products" on products for update to authenticated
using (factory_id = current_factory_id() and is_manager());

create policy "delete products" on products for delete using (
  factory_id = current_factory_id() and is_manager()
);

-- Seed the starting catalog for every existing factory (once).
insert into products (factory_id, name, category, client_id)
select f.id, p.name, p.category, gen_random_uuid()::text
from factories f
cross join (values
  ('MR Okomo', 'Plywood'),
  ('SMR Okomo', 'Plywood'),
  ('MR Gurjan', 'Plywood'),
  ('SMR Gurjan', 'Plywood'),
  ('MR BB', 'Blockboard'),
  ('TMR BB', 'Blockboard'),
  ('Pine BB', 'Blockboard')
) as p(name, category)
where not exists (select 1 from products pr where pr.factory_id = f.id);
