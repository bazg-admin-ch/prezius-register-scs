CREATE INDEX IF NOT EXISTS idx_legacy_owner_legacy_seq_nr ON legacy_owner(legacy_sequence_number);

CREATE INDEX IF NOT EXISTS idx_mark_registration_shab_seq_nr ON registration(shab_sequence_number);
CREATE INDEX IF NOT EXISTS idx_mark_registration_mark_type ON registration(mark_type);
CREATE INDEX IF NOT EXISTS idx_mark_registration_licence_type ON registration(licence_type);
CREATE INDEX IF NOT EXISTS idx_mark_descriptor_legacy_seq_nr ON mark_descriptor(legacy_sequence_number);
CREATE INDEX IF NOT EXISTS idx_mark_frame_legacy_seq_nr ON mark_frame(legacy_sequence_number);