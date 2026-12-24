-- v1.4: Hot Press (plywood) customized production format.
-- Departments can be marked as a Hot Press section; lots then carry press
-- details (size, thickness, ply, pressure, temperature, times, product) and
-- the shift carries a consumables chart finalized at end of shift.

alter table departments
  add column if not exists section text not null default 'standard';

update departments set section = 'hot_press' where name ilike '%hot%press%';

alter table lots
  add column if not exists size_length double precision,
  add column if not exists size_width double precision,
  add column if not exists thickness_mm integer,
  add column if not exists ply text,
  add column if not exists pressure text,
  add column if not exists temperature text,
  add column if not exists in_time text,
  add column if not exists out_time text,
  add column if not exists product_name text,
  add column if not exists glue_line text,
  add column if not exists na_value text;

alter table production_entries
  add column if not exists consumables jsonb not null default '{}'::jsonb;
