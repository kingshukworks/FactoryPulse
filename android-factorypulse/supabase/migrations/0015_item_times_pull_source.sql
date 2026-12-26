-- v2.0.2: EOD items carry press in/out times; finishing batches mark
-- re-pulls of an earlier shift's pending-for-process pcs.
alter table production_items add column if not exists in_time text;
alter table production_items add column if not exists out_time text;
alter table finishing_batches add column if not exists pull_source text;
