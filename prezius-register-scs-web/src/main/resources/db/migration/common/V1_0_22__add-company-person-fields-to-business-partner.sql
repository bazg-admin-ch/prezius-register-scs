ALTER TABLE business_partner ADD COLUMN IF NOT EXISTS company_name VARCHAR(255);
ALTER TABLE business_partner ADD COLUMN IF NOT EXISTS person_first_name VARCHAR(255);
ALTER TABLE business_partner ADD COLUMN IF NOT EXISTS person_last_name VARCHAR(255);
ALTER TABLE business_partner ADD COLUMN IF NOT EXISTS legal_form VARCHAR(10);
