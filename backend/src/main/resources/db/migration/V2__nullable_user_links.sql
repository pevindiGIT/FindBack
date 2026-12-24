-- Authentication is added in a later phase. Until then items and claims have
-- no logged-in user, so these links must be allowed to stay empty.
ALTER TABLE items  ALTER COLUMN reported_by DROP NOT NULL;
ALTER TABLE claims ALTER COLUMN claimant_id DROP NOT NULL;
