ALTER TABLE registration ADD COLUMN IF NOT EXISTS expiration_warning_sent_at TIMESTAMP;
ALTER TABLE registration ADD COLUMN IF NOT EXISTS expiration_notice_sent_at TIMESTAMP;

ALTER TABLE registration_change_log ADD COLUMN IF NOT EXISTS reason VARCHAR(255) NOT NULL DEFAULT 'LEGACY_DATA_SYNCHRONIZATION';
ALTER TABLE registration_change_log ADD COLUMN IF NOT EXISTS application_id UUID;
