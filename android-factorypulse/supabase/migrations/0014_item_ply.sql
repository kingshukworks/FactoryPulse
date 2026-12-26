-- v2.0.1: EOD items classify by number of ply as well (9-ply vs 11-ply are
-- different serial numbers even for the same product / size / thickness).
alter table production_items add column if not exists ply text;
