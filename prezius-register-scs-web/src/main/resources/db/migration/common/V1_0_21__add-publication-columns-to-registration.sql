ALTER TABLE registration ADD COLUMN IF NOT EXISTS publication_id UUID;
ALTER TABLE registration ADD COLUMN IF NOT EXISTS publication_number VARCHAR(255);
