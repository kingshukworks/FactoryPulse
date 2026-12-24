-- Team management: admins, per-department supervisors, entry deletion, rejection reasons
alter table profiles add column if not exists department_id uuid references departments(id) on delete set null;
alter table profiles drop constraint if exists profiles_role_check;
alter table profiles add constraint profiles_role_check check (role in ('owner', 'supervisor', 'admin'));
alter table lots add column if not exists rejection_reason text;

create or replace function is_manager() returns boolean
language sql stable set search_path = public as $$
  select exists (select 1 from profiles where id = auth.uid() and role in ('owner', 'admin'))
$$;

create or replace function is_admin() returns boolean
language sql stable set search_path = public as $$
  select exists (select 1 from profiles where id = auth.uid() and role = 'admin')
$$;

create or replace function is_supervisor() returns boolean
language sql stable set search_path = public as $$
  select exists (select 1 from profiles where id = auth.uid() and role = 'supervisor')
$$;

create or replace function my_department_id() returns uuid
language sql stable set search_path = public as $$
  select department_id from profiles where id = auth.uid()
$$;

-- Profiles: members of a factory see each other; managers administer the team
drop policy if exists "read own profile" on profiles;
drop policy if exists "insert own profile" on profiles;
create policy "read profiles" on profiles for select
using (id = auth.uid() or (is_manager() and factory_id = current_factory_id()));
create policy "insert own profile" on profiles for insert with check (id = auth.uid());

create policy "update team member" on profiles for update to authenticated
using (
  factory_id = current_factory_id()
  and id != auth.uid()
  and (is_owner() or (is_admin() and role = 'supervisor'))
)
with check (
  factory_id = current_factory_id()
  and (is_owner() or role = 'supervisor')
  and (department_id is null or exists (
    select 1 from departments d where d.id = department_id and d.factory_id = factory_id))
);

create policy "remove team member" on profiles for delete to authenticated
using (
  factory_id = current_factory_id()
  and id != auth.uid()
  and (is_owner() or (is_admin() and role = 'supervisor'))
);

-- Entries: supervisors bound to a department may only touch that department
drop policy if exists "insert entries" on production_entries;
drop policy if exists "update entries" on production_entries;
drop policy if exists "delete entries" on production_entries;

create policy "insert entries" on production_entries for insert with check (
  factory_id = current_factory_id()
  and created_by = auth.uid()
  and (not is_supervisor() or my_department_id() is null or department_id = my_department_id())
);

create policy "update entries" on production_entries for update to authenticated
using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and (not is_supervisor() or my_department_id() is null or department_id = my_department_id())
)
with check (
  factory_id = current_factory_id()
  and (not is_supervisor() or my_department_id() is null or department_id = my_department_id())
);

create policy "delete entries" on production_entries for delete using (
  factory_id = current_factory_id()
  and (is_manager() or (created_by = auth.uid() and status = 'open'))
);

-- Lots follow the entry's department restriction
drop policy if exists "insert lots" on lots;
drop policy if exists "update lots" on lots;
drop policy if exists "delete lots" on lots;

create policy "insert lots" on lots for insert with check (
  factory_id = current_factory_id()
  and created_by = auth.uid()
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "update lots" on lots for update to authenticated
using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);

create policy "delete lots" on lots for delete using (
  factory_id = current_factory_id()
  and (created_by = auth.uid() or is_manager())
  and exists (
    select 1 from production_entries e where e.id = entry_id and e.status = 'open'
      and (not is_supervisor() or my_department_id() is null or e.department_id = my_department_id())
  )
);
