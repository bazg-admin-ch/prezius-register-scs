-- Create new columns
ALTER TABLE registration_change_log ADD COLUMN IF NOT EXISTS legacy_inhaber_jn_composite_key VARCHAR;

-- Add missing indexes
CREATE INDEX IF NOT EXISTS idx_registration_change_log_legacy_shab_sequence_number ON registration_change_log(legacy_shab_sequence_number);
CREATE INDEX IF NOT EXISTS idx_registration_change_log_legacy_inhaber_jn_composite_key ON registration_change_log(legacy_inhaber_jn_composite_key);