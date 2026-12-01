
CREATE TABLE IF NOT EXISTS business_partner (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address_street VARCHAR(255),
    address_number VARCHAR(50),
    address_zip_code VARCHAR(20),
    address_city VARCHAR(255),
    address_country VARCHAR(255),
    phone_number VARCHAR(50),
    email VARCHAR(255),
    correspondence_language VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS legacy_owner (
    id UUID PRIMARY KEY,
    legacy_sequence_number BIGINT NOT NULL,
    matched_business_partner_id VARCHAR(255),
    name VARCHAR(255) NOT NULL,
    address_street1 VARCHAR(255),
    address_street2 VARCHAR(255),
    address_street3 VARCHAR(255),
    address_zip_code VARCHAR(20),
    address_city VARCHAR(255),
    address_country VARCHAR(255),
    phone_number1 VARCHAR(50),
    phone_number2 VARCHAR(50),
    phone_number_international VARCHAR(50),
    email VARCHAR(255),
    correspondence_language VARCHAR(10),
    contact_person VARCHAR(255),
    business_type VARCHAR(100),
    remark TEXT,
    created_at TIMESTAMP NOT NULL,
    modified_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_legacy_owner_business_partner FOREIGN KEY (matched_business_partner_id) REFERENCES business_partner(id)
);

CREATE INDEX idx_legacy_owner_sequence_number ON legacy_owner(legacy_sequence_number);

CREATE TABLE IF NOT EXISTS registration (
    id UUID PRIMARY KEY,
    type VARCHAR(255) NOT NULL,
    business_id VARCHAR(255) NOT NULL,
    shab_sequence_number BIGINT NOT NULL,
    business_partner_id VARCHAR(255),
    legacy_owner_id UUID,
    pdf_document_id_en VARCHAR(255),
    pdf_document_id_de VARCHAR(255),
    pdf_document_id_fr VARCHAR(255),
    pdf_document_id_it VARCHAR(255),
    remark TEXT,
    applied_on DATE,
    registered_on DATE,
    valid_from DATE,
    last_renewal_on DATE,
    expires_on DATE,
    deleted_on DATE,
    created_at TIMESTAMP NOT NULL,
    modified_at TIMESTAMP NOT NULL,

    licence_type VARCHAR(255),
    mark_type VARCHAR(255),
    mark_registration_id UUID,
    characters_combination VARCHAR(255),
    numbers_combination VARCHAR(255),
    elevated BOOLEAN,

    CONSTRAINT fk_registration_mark_registration FOREIGN KEY (mark_registration_id) REFERENCES registration(id),
    CONSTRAINT fk_registration_business_partner FOREIGN KEY (business_partner_id) REFERENCES business_partner(id),
    CONSTRAINT fk_registration_legacy_owner FOREIGN KEY (legacy_owner_id) REFERENCES legacy_owner(id)
);

CREATE TABLE IF NOT EXISTS registration_change_log (
    id UUID PRIMARY KEY,
    change_type VARCHAR(50) NOT NULL,
    registration_id UUID NOT NULL,
    legacy_shab_sequence_number BIGINT,
    changed_on DATE NOT NULL,
    old_legacy_owner_id UUID,
    old_business_partner_id VARCHAR(255),
    old_business_partner_name VARCHAR(255),

    -- Add foreign key constraint
    CONSTRAINT fk_registration_change_log_registration FOREIGN KEY (registration_id) REFERENCES registration(id)
);

CREATE INDEX idx_registration_change_log_registration ON registration_change_log(registration_id);

--------------------

CREATE TABLE IF NOT EXISTS mark_frame (
    id UUID PRIMARY KEY,
    legacy_sequence_number BIGINT NOT NULL,
    description_de VARCHAR(255),
    description_fr VARCHAR(255),
    description_it VARCHAR(255),
    description_en VARCHAR(255),
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    modified_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mark_descriptor (
    id UUID PRIMARY KEY,
    legacy_sequence_number BIGINT NOT NULL,
    description_de VARCHAR(255),
    description_fr VARCHAR(255),
    description_it VARCHAR(255),
    description_en VARCHAR(255),
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    modified_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mark_frame_to_mark_registration (
    mark_frame_id UUID NOT NULL,
    mark_registration_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    modified_at TIMESTAMP,
    PRIMARY KEY (mark_frame_id, mark_registration_id),
    CONSTRAINT fk_mark_frame_to_registration_frame FOREIGN KEY (mark_frame_id) REFERENCES mark_frame (id),
    CONSTRAINT fk_mark_frame_to_registration_registration FOREIGN KEY (mark_registration_id) REFERENCES registration (id)
);

CREATE TABLE IF NOT EXISTS mark_descriptor_to_mark_registration (
    mark_descriptor_id UUID NOT NULL,
    mark_registration_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    modified_at TIMESTAMP,
    PRIMARY KEY (mark_descriptor_id, mark_registration_id),
    CONSTRAINT fk_mark_descriptor_to_registration_descriptor FOREIGN KEY (mark_descriptor_id) REFERENCES mark_descriptor (id),
    CONSTRAINT fk_mark_descriptor_to_registration_registration FOREIGN KEY (mark_registration_id) REFERENCES registration (id)
);

CREATE INDEX idx_mark_frame_to_reg_frame_id ON mark_frame_to_mark_registration (mark_frame_id);
CREATE INDEX idx_mark_frame_to_reg_registration_id ON mark_frame_to_mark_registration (mark_registration_id);
CREATE INDEX idx_mark_descriptor_to_reg_descriptor_id ON mark_descriptor_to_mark_registration (mark_descriptor_id);
CREATE INDEX idx_mark_descriptor_to_reg_registration_id ON mark_descriptor_to_mark_registration (mark_registration_id);
