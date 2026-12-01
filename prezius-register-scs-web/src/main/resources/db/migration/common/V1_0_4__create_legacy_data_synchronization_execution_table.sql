CREATE TABLE legacy_data_synchronization_execution (
    id UUID PRIMARY KEY,
    legacy_entity VARCHAR(255) NOT NULL,
    last_executed_on DATE NOT NULL,
    CONSTRAINT uk_legacy_entity UNIQUE (legacy_entity)
);

CREATE INDEX idx_legacy_entity ON legacy_data_synchronization_execution(legacy_entity);

INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('bbaa34f2-cf22-4668-b1e0-0a39a2e531f5', 'INHABER', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('4ff5914c-6daf-47f8-92a2-c3da15df6b64', 'RAHMEN', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('56ecef66-0801-4cc2-9627-986b9ff57e29', 'MERKMAL', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('ad67c3fd-b02c-4f50-ac70-171e0ca37185', 'ZEICHEN', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('56c0f329-e602-4e9c-a399-b018e497c6c4', 'BEWILLIGUNG', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('e64e36b7-f591-42ac-a0c9-91766787fb8d', 'ZU_RAHMEN', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('87ed4a8c-50a8-42b2-afb1-07aea7789f02', 'ZU_MERKMAL', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('973cca03-1509-4f2f-93bc-868236a52873', 'SHAB', '1970-01-01');
INSERT INTO legacy_data_synchronization_execution (id, legacy_entity, last_executed_on)
VALUES ('f4a8703c-15e6-4496-941e-cd28a541cef2', 'INHABER_JN', '1970-01-01');