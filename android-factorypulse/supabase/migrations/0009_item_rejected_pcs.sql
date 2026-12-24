-- v1.4.5: End-of-day production items also record rejected pcs.
alter table production_items
  add column if not exists rejected_pcs integer not null default 0 check (rejected_pcs >= 0);
