-- Existing rooms already have a UNIQUE invite_code column.
ALTER TABLE rooms ADD COLUMN password_hash VARCHAR(100) NULL AFTER visibility;
