-- The role helpers read `profiles`, so they must bypass RLS themselves,
-- otherwise policies on profiles (team read/update/delete) recurse and fail.
alter function is_owner() security definer;
alter function is_manager() security definer;
alter function is_admin() security definer;
alter function is_supervisor() security definer;
alter function my_department_id() security definer;
