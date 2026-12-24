-- Employee directory (owner/admin managed, visible to the whole factory)
create table if not exists employees (
  id uuid primary key default gen_random_uuid(),
  factory_id uuid not null references factories(id) on delete cascade,
  full_name text not null,
  department_id uuid references departments(id) on delete set null,
  phone text,
  active boolean not null default true,
  created_at timestamptz not null default now()
);
alter table employees enable row level security;
create policy "read employees" on employees for select
using (factory_id = current_factory_id());
create policy "insert employees" on employees for insert with check
(factory_id = current_factory_id() and is_manager());
create policy "update employees" on employees for update
using (factory_id = current_factory_id() and is_manager());
create policy "delete employees" on employees for delete
using (factory_id = current_factory_id() and is_manager());

-- Supervisors log the current shift only; the owner and admins may backdate.
create or replace function enforce_entry_date() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if not coalesce(is_manager(), false)
     and new.entry_date <> (now() at time zone 'Asia/Kolkata')::date then
    raise exception 'BACKDATED_ENTRY_BLOCKED';
  end if;
  return new;
end;
$$;
drop trigger if exists enforce_entry_date_trg on production_entries;
create trigger enforce_entry_date_trg
before insert or update of entry_date on production_entries
for each row execute function enforce_entry_date();
