-- v1.6: Phone-number login. Workers sign in with their mobile number and a
-- password (the client maps the number to a hidden app address), the profile
-- stores the number, and the owner can reset a member's password directly.

alter table profiles add column if not exists phone text;
create unique index if not exists profiles_phone_key on profiles (phone) where phone is not null;

-- signup_profile gains an optional phone param (overload keeps old callers working).
create or replace function signup_profile(p_full_name text, p_role text, p_factory_name text default null, p_factory_code text default null, p_phone text default null)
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
  insert into profiles (id, full_name, role, factory_id, phone)
  values (uid, p_full_name, p_role, fid, nullif(btrim(coalesce(p_phone, '')), ''));
  return fid;
end $$;

grant execute on function signup_profile(text, text, text, text, text) to anon, authenticated;

-- Owner (or the member) sets a password directly -- no email needed.
create or replace function public.set_member_password(target uuid, new_password text)
returns void
language plpgsql security definer set search_path = public, extensions as $$
begin
  if auth.uid() is null then
    raise exception 'NOT_AUTHENTICATED';
  end if;
  if not (
    auth.uid() = target
    or exists (
      select 1 from profiles me
      where me.id = auth.uid() and me.role = 'owner'
        and me.factory_id = (select p.factory_id from profiles p where p.id = target)
    )
  ) then
    raise exception 'FORBIDDEN';
  end if;
  if length(new_password) < 6 then
    raise exception 'WEAK_PASSWORD';
  end if;
  update auth.users set encrypted_password = crypt(new_password, gen_salt('bf')) where id = target;
  if not found then
    raise exception 'USER_NOT_FOUND';
  end if;
end $$;

grant execute on function public.set_member_password(uuid, text) to authenticated;
