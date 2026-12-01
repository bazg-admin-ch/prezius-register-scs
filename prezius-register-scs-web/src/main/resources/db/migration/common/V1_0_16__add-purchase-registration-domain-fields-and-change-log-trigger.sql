ALTER TABLE registration ADD COLUMN IF NOT EXISTS next_surveillance_due_on DATE;

ALTER TABLE business_partner ADD COLUMN IF NOT EXISTS uid VARCHAR(255);
ALTER TABLE business_partner ADD COLUMN IF NOT EXISTS uid_valid_until DATE;

ALTER TABLE registration_change_log ADD COLUMN IF NOT EXISTS "trigger" VARCHAR(255) NOT NULL DEFAULT 'LEGACY_DATA_SYNCHRONIZATION';
UPDATE registration_change_log SET "trigger" = reason WHERE reason IS NOT NULL;
