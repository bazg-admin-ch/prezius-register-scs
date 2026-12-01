-- Removes duplicate index. There is already idx_legacy_owner_legacy_seq_nr
DROP INDEX IF EXISTS idx_legacy_owner_sequence_number;

CREATE INDEX IF NOT EXISTS idx_legacy_owner_legacy_sequence_number_desc ON legacy_owner(legacy_sequence_number desc nulls last);
CREATE INDEX IF NOT EXISTS idx_legacy_owner_matched_business_partner_id ON legacy_owner(matched_business_partner_id);
CREATE INDEX IF NOT EXISTS idx_registration_legacy_owner_id ON registration(legacy_owner_id);
