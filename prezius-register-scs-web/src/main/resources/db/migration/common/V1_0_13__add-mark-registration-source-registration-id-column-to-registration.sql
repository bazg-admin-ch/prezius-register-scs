-- Create new column
ALTER TABLE registration ADD COLUMN IF NOT EXISTS mark_image_source_registration_id UUID default NULL;
