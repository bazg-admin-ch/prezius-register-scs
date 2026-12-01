-- Create new column
ALTER TABLE registration ADD COLUMN IF NOT EXISTS licence_registration_id UUID;
ALTER TABLE registration DROP CONSTRAINT IF EXISTS fk_registration_licence_registration;
ALTER TABLE registration ADD CONSTRAINT fk_registration_licence_registration FOREIGN KEY (licence_registration_id) REFERENCES registration(id);

-- Remove old column
ALTER TABLE registration DROP CONSTRAINT IF EXISTS fk_registration_mark_registration;
ALTER TABLE registration DROP COLUMN IF EXISTS mark_registration_id;

-- Change type of pdfDocumentLink
ALTER TABLE registration ALTER COLUMN pdf_document_id_de TYPE UUID USING pdf_document_id_de::UUID;
ALTER TABLE registration ALTER COLUMN pdf_document_id_en TYPE UUID USING pdf_document_id_en::UUID;
ALTER TABLE registration ALTER COLUMN pdf_document_id_fr TYPE UUID USING pdf_document_id_fr::UUID;
ALTER TABLE registration ALTER COLUMN pdf_document_id_it TYPE UUID USING pdf_document_id_it::UUID;