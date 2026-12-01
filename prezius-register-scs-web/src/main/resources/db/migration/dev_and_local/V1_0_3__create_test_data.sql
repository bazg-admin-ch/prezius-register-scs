--- BusinessPartners and Legacy Owners ---
INSERT INTO business_partner (id, name, address_street, address_number, address_zip_code, address_city, address_country, phone_number, email, correspondence_language)
VALUES ('BP_TEST_001', 'Swiss Precision Ltd', 'Bahnhofstrasse', '25', '8001', 'Zürich', 'CH', '+41 44 123 4567', 'contact@swissprecision.ch', 'de'),
       ('BP_TEST_002', 'Alpine Watches SA', 'Route du Lac', '17', '1007', 'Lausanne', 'CH', '+41 21 987 6543', 'info@alpinewatches.ch', 'fr');

INSERT INTO legacy_owner (id, legacy_sequence_number, matched_business_partner_id, name, address_street1, address_street2, address_street3, address_zip_code, address_city,
                          address_country, phone_number1, phone_number2, phone_number_international, email, correspondence_language, contact_person, business_type, remark,
                          created_at, modified_at)
VALUES ('d79390db-8f20-459f-9218-664231963679', 90001, 'BP_TEST_001', 'Swiss Precision Ltd', 'Bahnhofstrasse', '25', null, '8001', 'Zürich', 'CH', '044 123 4567', null,
        '+41 44 123 4567', 'contact@swissprecision.ch', 'de', 'Hans Müller', 'Corporation', 'Premium watchmaker', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('7d8e5c4d-1054-4c12-9a5e-8fdeb18f7441', 90002, 'BP_TEST_002', 'Alpine Watches SA', 'Route du Lac', '17', null, '1007', 'Lausanne', 'CH', '021 987 6543', null,
        '+41 21 987 6543', 'info@alpinewatches.ch', 'fr', 'Marie Dupont', 'Corporation', 'Luxury watch manufacturer', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('c590175d-0865-4383-ae1d-86fc96c98d0e', 90003, null, 'Swiss Legal Advisors', 'Bundesplatz', '3', 'Suite 401', '3005', 'Bern', 'CH', '031 456 7890', null, '+41 31 456 7890',
        'contact@swisslegal.ch', 'de', 'Peter Schweizer', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('7ec4b8e1-bd65-4a12-a43a-82eb94f16b90', 90004, null, 'Helvetic Counsel AG', 'Bärengasse', '12', 'Suite 302', '8001', 'Zürich', 'CH', '044 211 77 44', null,
        '+41 44 211 77 44', 'contact@helveticcounsel.ch', 'de', 'Manuel Egger', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('96e1d447-4ad0-4b1a-b3be-ef7e4018e78a', 90005, null, 'AlpLex Solutions', 'Freie Strasse', '45', 'Floor 201', '4051', 'Basel', 'CH', '061 312 98 22', null,
        '+41 61 312 98 22', 'contact@alplexsolutions.ch', 'de', 'Sandra Steiner', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('c5d5a45c-59c0-430d-93fa-97ea3874b99d', 90006, null, 'JuraVita GmbH', 'Marktgasse', '27', 'Suite 415', '3011', 'Bern', 'CH', '031 234 56 78', null, '+41 31 234 56 78',
        'contact@juravita.ch', 'de', 'Urs Keller', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('2d8634a9-ea68-4b3c-98a3-7e3fa63cc11e', 90007, null, 'LexSwiss Partners', 'Rue du Rhône', '8', 'Suite 119', '1204', 'Genève', 'CH', '022 418 22 21', null,
        '+41 22 418 22 21', 'contact@lexswisspartners.ch', 'de', 'Claudia Baumann', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('7acdf6c6-9e55-487d-b84d-f2eb803e89f4', 90008, null, 'Advokatur Winterthur', 'Bahnhofstrasse', '63', 'Floor 207', '8400', 'Winterthur', 'CH', '052 223 45 67', null,
        '+41 52 223 45 67', 'contact@advokaturwinterthur.ch', 'de', 'Philipp Schmid', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('acac803c-9b47-46ea-b41a-267e2d2c5c4b', 90009, null, 'Notariat Zürichsee', 'Seestrasse', '5', 'Suite 203', '8700', 'Küsnacht', 'CH', '044 912 34 56', null,
        '+41 44 912 34 56', 'contact@notariatzurichsee.ch', 'de', 'Marina Flückiger', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('13f857ed-44f4-433c-9b0c-2f46d57210c1', 90010, null, 'Eidgenoss Legal Group', 'Hauptstrasse', '78', 'Suite 110', '4600', 'Olten', 'CH', '062 212 09 98', null,
        '+41 62 212 09 98', 'contact@eidgenosslegal.ch', 'de', 'Jonas Marti', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('ee14ef65-3e0e-42b0-bfd3-165e4ea1c9c6', 90011, null, 'Confide Lex GmbH', 'Löwenstrasse', '36', 'Floor 304', '6004', 'Luzern', 'CH', '041 240 55 81', null,
        '+41 41 240 55 81', 'contact@confidelex.ch', 'de', 'Nadine Gisler', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('a4bf82de-6a64-4312-a488-17dba049c1d1', 90012, null, 'Rechtsdienst Alpenblick', 'Gotthardstrasse', '19', 'Suite 222', '6300', 'Zug', 'CH', '041 711 22 33', null,
        '+41 41 711 22 33', 'contact@rechtsdienstalpenblick.ch', 'de', 'Stefan Bürki', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('d6c839c7-0ad8-4c90-98de-985b2d83635c', 90013, null, 'Lexperts Consulting', 'Zähringerstrasse', '50', 'Floor 402', '8001', 'Zürich', 'CH', '044 265 77 88', null,
        '+41 44 265 77 88', 'contact@lexpertsconsulting.ch', 'de', 'Petra Niederhauser', 'Partnership', 'Legal representatives', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


--- Mark attributes ---
INSERT
INTO mark_frame (id, legacy_sequence_number, description_de, description_fr, description_it, description_en, remark, created_at, modified_at)
VALUES ('6a199267-a27d-4fa1-ab07-b281bd718288', 1001, 'Rechteckig', 'Rectangulaire', 'Rettangolare', 'Rectangular', 'Standard frame', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('f1137c7a-ef52-4e50-8bb1-db709ce4f6de', 1002, 'Rund', 'Rond', 'Rotondo', 'Round', 'Premium style', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('b334aa6d-bfcf-4893-8d5a-58ca5e1589e2', 1003, 'Oval', 'Ovale', 'Ovale', 'Oval', 'Deluxe edition', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO mark_descriptor (id, legacy_sequence_number, description_de, description_fr, description_it, description_en, remark, created_at, modified_at)
VALUES ('1a244a89-9681-4c15-ac51-8cedda637fc0', 1001, 'Bär', 'Arbre', 'Albero', 'Tree', 'Tree logo', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('2364bd14-c6ae-4417-989a-47dcbcd94555', 1002, 'Baum', 'Ours', 'Orso', 'Bear', 'Bear logo', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('8f1863d9-0e94-4694-ab2a-631144533733', 1003, 'Sonne', 'Soleil', 'Sole', 'Sun', 'Sun logo', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


--- MarkRegistrations
INSERT INTO registration (id, type, business_id, shab_sequence_number, business_partner_id, legacy_owner_id, remark, applied_on, registered_on, valid_from, last_renewal_on,
                          expires_on, deleted_on, created_at, modified_at, mark_type, characters_combination, numbers_combination, elevated)
VALUES ('e791bd0a-a874-46f2-8f7b-1820e3c2a524', 'MARK', 'MARK-RM-001', 95001, 'BP_TEST_001', 'd79390db-8f20-459f-9218-664231963679', 'Active and renewed twice', '1996-01-15',
        '1996-04-01', '1996-04-01', '2016-04-01', '2026-04-01', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'RESPONSIBILITY_MARK', 'BRX', '123', true),
       ('80ae9370-dcc0-4b8c-be86-2010b5b18283', 'MARK', 'MARK-RM-002', 95002, 'BP_TEST_001', 'd79390db-8f20-459f-9218-664231963679', 'Active and renewed once', '2007-07-15',
        '2007-10-01', '2007-10-01', '2017-10-01', '2027-10-01', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'RESPONSIBILITY_MARK', 'BRX', '123', true),
       ('b0ace1d8-31eb-4f1b-bd38-586ecf4dbcf2', 'MARK', 'MARK-MM-001', 95003, 'BP_TEST_002', '7d8e5c4d-1054-4c12-9a5e-8fdeb18f7441', 'Active and not renewed', '2023-01-20',
        '2023-02-05', '2023-02-05', null, '2033-02-05', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'MELTERS_MARK', 'AMS', '456', false),
       ('d075e423-ac8a-4e1a-8483-a16a2b494725', 'MARK', 'MARK-MM-001', 95004, null, 'c590175d-0865-4383-ae1d-86fc96c98d0e', 'Active and not renewed', '2025-01-25', '2025-02-10',
        '2025-02-10', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('7aa9e3d6-97fb-46ce-a66f-cbee3117976b', 'MARK', 'MARK-AM-001', 95005, 'BP_TEST_002', '7d8e5c4d-1054-4c12-9a5e-8fdeb18f7441', 'Expired', '2014-11-30', '2014-12-24',
        '2014-12-24', null, '2024-12-24', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ASSAYERS_MARK', 'ASM', '012', false),
       ('aa7582f2-ec90-4949-a519-135b0968c9b6', 'MARK', 'MARK-CRM-001', 95006, 'BP_TEST_001', 'd79390db-8f20-459f-9218-664231963679', 'Deleted', '2022-02-05', '2022-02-20',
        '2022-02-20', null, '2032-02-20', '2025-04-24', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'COLLECTIVE_RESPONSIBILITY_MARK', 'CRM', '345', true),
       ('b67c705a-bf8b-4a8e-9539-8d442b495cf2', 'MARK', 'MARK-MM-001', 95007, null, '7ec4b8e1-bd65-4a12-a43a-82eb94f16b90', 'Active and not renewed', '2016-04-22', '2016-06-17',
        '2016-06-17', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('85c1a032-60e6-4f4d-a9b7-97efb92c49ce', 'MARK', 'MARK-MM-001', 95008, null, '7ec4b8e1-bd65-4a12-a43a-82eb94f16b90', 'Active and not renewed', '2017-10-12', '2017-11-25',
        '2017-11-25', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('93de8b5e-0e19-4326-9953-41e03df53a36', 'MARK', 'MARK-MM-001', 95009, null, '96e1d447-4ad0-4b1a-b3be-ef7e4018e78a', 'Active and not renewed', '2012-02-01', '2012-04-30',
        '2012-04-30', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('d3c2a7ce-7eeb-410a-97c9-48908e544e38', 'MARK', 'MARK-MM-001', 95010, null, 'c5d5a45c-59c0-430d-93fa-97ea3874b99d', 'Active and not renewed', '2010-11-05', '2011-02-22',
        '2011-02-22', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('d82c2e47-c9ed-4153-86e9-3ff0a5a68b8d', 'MARK', 'MARK-MM-001', 95011, null, 'c5d5a45c-59c0-430d-93fa-97ea3874b99d', 'Active and not renewed', '2019-07-29', '2019-09-12',
        '2019-09-12', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('bf42995e-2ec7-4dca-a51d-64c7b1ed95de', 'MARK', 'MARK-MM-001', 95012, null, '2d8634a9-ea68-4b3c-98a3-7e3fa63cc11e', 'Active and not renewed', '2011-03-02', '2011-04-10',
        '2011-04-10', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('c6b8859b-355e-49b6-8a30-2458e7c7d1ee', 'MARK', 'MARK-MM-001', 95013, null, '7acdf6c6-9e55-487d-b84d-f2eb803e89f4', 'Active and not renewed', '2015-01-11', '2015-02-19',
        '2015-02-19', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('f165ecfa-65b0-4f12-95ef-251f53ba5f8a', 'MARK', 'MARK-MM-001', 95014, null, 'acac803c-9b47-46ea-b41a-267e2d2c5c4b', 'Active and not renewed', '2021-03-25', '2021-04-15',
        '2021-04-15', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('fd56e356-cda1-40e6-bd15-7a088fb0b8b8', 'MARK', 'MARK-MM-001', 95015, null, 'acac803c-9b47-46ea-b41a-267e2d2c5c4b', 'Active and not renewed', '2018-10-04', '2018-11-10',
        '2018-11-10', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('54c6cbcf-08ac-4f97-93b6-95a1b8af88a7', 'MARK', 'MARK-MM-001', 95016, null, '13f857ed-44f4-433c-9b0c-2f46d57210c1', 'Active and not renewed', '2023-01-13', '2023-03-03',
        '2023-03-03', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('c28e21a6-fef5-42c1-882d-1b6c3a8e0b35', 'MARK', 'MARK-MM-001', 95017, null, 'ee14ef65-3e0e-42b0-bfd3-165e4ea1c9c6', 'Active and not renewed', '2014-06-21', '2014-07-05',
        '2014-07-05', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('dfc8b29a-b37e-45aa-9403-3ac2f04d3d26', 'MARK', 'MARK-MM-001', 95018, null, 'a4bf82de-6a64-4312-a488-17dba049c1d1', 'Active and not renewed', '2020-05-19', '2020-08-10',
        '2020-08-10', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('be4cbe0c-8df8-4f19-bb26-daf3ce2f8b91', 'MARK', 'MARK-MM-001', 95019, null, 'd6c839c7-0ad8-4c90-98de-985b2d83635c', 'Active and not renewed', '2018-07-28', '2018-08-21',
        '2018-08-21', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true),
       ('354d86e7-3f1e-4c30-97ee-9efbd2760cd3', 'MARK', 'MARK-MM-001', 95020, null, 'd6c839c7-0ad8-4c90-98de-985b2d83635c', 'Active and not renewed', '2010-03-15', '2010-04-19',
        '2010-04-19', null, '2035-02-10', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_MARK', 'IMS', '789', true);


INSERT INTO registration_change_log (id, change_type, registration_id, legacy_shab_sequence_number, changed_on, old_legacy_owner_id, old_business_partner_id,
                                     old_business_partner_name)
VALUES ('298813f5-33a6-4cf0-95fe-e3f3813b0577', 'REGISTRATION', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524', 98001, '1996-04-01', null, null, null),
       ('112826fb-7455-46c5-99e3-eaaa396bb3e4', 'RENEWAL', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524', 98002, '2006-04-01', null, null, null),
       ('e12c036f-d1c1-417a-801e-5b2564246065', 'RENEWAL', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524', 98003, '2016-04-01', null, null, null),
       ('74bbc36e-f857-4886-aa12-58d5abfa9b83', 'REGISTRATION', '80ae9370-dcc0-4b8c-be86-2010b5b18283', 98004, '2007-10-01', null, null, null),
       ('9513ef69-71f1-41ba-8189-e49af7b2f126', 'RENEWAL', '80ae9370-dcc0-4b8c-be86-2010b5b18283', 98005, '2017-10-01', null, null, null),
       ('c42ba761-858a-4250-9b26-44b8dfbeb032', 'REGISTRATION', 'b0ace1d8-31eb-4f1b-bd38-586ecf4dbcf2', 98006, '2023-02-05', null, null, null),
       ('ca41ce15-6e46-4a9b-8e6a-cdf13d435b22', 'REGISTRATION', 'd075e423-ac8a-4e1a-8483-a16a2b494725', 98007, '2025-02-10', null, null, null),
       ('910aedf1-9899-4bf0-b3ab-991b10f3fb6a', 'REGISTRATION', '7aa9e3d6-97fb-46ce-a66f-cbee3117976b', 98008, '2024-12-24', null, null, null),
       ('09e8c4a0-90c6-4996-8963-d46c36ec6678', 'DELETION', '7aa9e3d6-97fb-46ce-a66f-cbee3117976b', 98009, '2024-12-24', null, null, null),
       ('e68d595a-fdca-4fbd-a1b3-89c1ca4dfa0d', 'REGISTRATION', 'aa7582f2-ec90-4949-a519-135b0968c9b6', 98010, '2022-02-20', null, null, null),
       ('a914b139-cce6-482b-8444-885e09d47dd0', 'DELETION', 'aa7582f2-ec90-4949-a519-135b0968c9b6', 98011, '2025-04-24', null, null, null);


-- LicenceRegistrations
INSERT INTO registration (id, type, business_id, shab_sequence_number, business_partner_id, legacy_owner_id, remark, applied_on, registered_on, valid_from, last_renewal_on,
                          expires_on, deleted_on, created_at, modified_at, licence_type, mark_registration_id)
VALUES ('217099e3-7b21-4224-bb45-c556a0b7cbb9', 'LICENCE', 'LIC-ML-001', 95001, 'BP_TEST_001', 'd79390db-8f20-459f-9218-664231963679', 'Melters licence test', '2023-03-01',
        '2023-03-15', '2023-03-15', null, '2028-03-15', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'MELTERS_LICENCE', 'b0ace1d8-31eb-4f1b-bd38-586ecf4dbcf2'),
       ('8a0f3b0b-ac0a-435e-89c0-1487f4a3d196', 'LICENCE', 'LIC-IML-001', 95002, 'BP_TEST_002', '7d8e5c4d-1054-4c12-9a5e-8fdeb18f7441', 'Individual melters licence test',
        '2023-03-05', '2023-03-20', '2023-03-20', null, '2028-03-20', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'INDIVIDUAL_MELTERS_LICENCE',
        'd075e423-ac8a-4e1a-8483-a16a2b494725'),
       ('c7dc006b-8c5f-41bb-b99e-b7421f09fe75', 'LICENCE', 'LIC-AL-001', 95003, 'BP_TEST_001', 'd79390db-8f20-459f-9218-664231963679', 'Assayer licence test', '2023-03-10',
        '2023-03-25', '2023-03-25', null, '2028-03-25', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ASSAYER_LICENCE', '7aa9e3d6-97fb-46ce-a66f-cbee3117976b'),
       ('ccb0294f-5a64-4ea5-8bb0-f61956a53f4c', 'LICENCE', 'LIC-PL-001', 95004, 'BP_TEST_002', '7d8e5c4d-1054-4c12-9a5e-8fdeb18f7441', 'Purchase licence test', '2023-03-15',
        '2023-03-30', '2023-03-30', null, '2028-03-30', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'PURCHASE_LICENCE', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524'),
       ('f400cb58-8b31-4c76-ac69-7c639c57de02', 'LICENCE', 'LIC-ALFTIB-001', 95001, 'BP_TEST_001', 'd79390db-8f20-459f-9218-664231963679', 'Additional licence test', '2023-03-20',
        '2023-04-05', '2023-04-05', null, '2028-04-05', null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING',
        'aa7582f2-ec90-4949-a519-135b0968c9b6');

INSERT INTO registration_change_log (id, change_type, registration_id, legacy_shab_sequence_number, changed_on, old_legacy_owner_id, old_business_partner_id,
                                     old_business_partner_name)
VALUES ('a4ebe87a-cf97-4b79-93f3-e5dfacb0c4ea', 'REGISTRATION', '217099e3-7b21-4224-bb45-c556a0b7cbb9', 98101, '2023-03-15', null, null, null),
       ('e15163d0-514e-40f6-9259-94a9545b14cc', 'REGISTRATION', '8a0f3b0b-ac0a-435e-89c0-1487f4a3d196', 98102, '2023-03-20', null, null, null),
       ('c7d91ac2-ec50-425c-a869-96aad64c52c9', 'REGISTRATION', 'c7dc006b-8c5f-41bb-b99e-b7421f09fe75', 98103, '2023-03-25', null, null, null),
       ('0dab8fb7-957a-4a41-be65-5445561183d2', 'REGISTRATION', 'ccb0294f-5a64-4ea5-8bb0-f61956a53f4c', 98104, '2023-03-30', null, null, null),
       ('8cb6b81a-17dc-4e31-8dd3-2afbe788ab4a', 'REGISTRATION', 'f400cb58-8b31-4c76-ac69-7c639c57de02', 98105, '2023-04-05', null, null, null);


-- connections
INSERT INTO mark_frame_to_mark_registration (mark_frame_id, mark_registration_id, created_at, modified_at)
VALUES ('6a199267-a27d-4fa1-ab07-b281bd718288', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('f1137c7a-ef52-4e50-8bb1-db709ce4f6de', 'b0ace1d8-31eb-4f1b-bd38-586ecf4dbcf2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('b334aa6d-bfcf-4893-8d5a-58ca5e1589e2', 'd075e423-ac8a-4e1a-8483-a16a2b494725', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('6a199267-a27d-4fa1-ab07-b281bd718288', '7aa9e3d6-97fb-46ce-a66f-cbee3117976b', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('f1137c7a-ef52-4e50-8bb1-db709ce4f6de', 'aa7582f2-ec90-4949-a519-135b0968c9b6', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO mark_descriptor_to_mark_registration (mark_descriptor_id, mark_registration_id, created_at, modified_at)
VALUES ('1a244a89-9681-4c15-ac51-8cedda637fc0', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('2364bd14-c6ae-4417-989a-47dcbcd94555', 'e791bd0a-a874-46f2-8f7b-1820e3c2a524', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('8f1863d9-0e94-4694-ab2a-631144533733', 'b0ace1d8-31eb-4f1b-bd38-586ecf4dbcf2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('1a244a89-9681-4c15-ac51-8cedda637fc0', 'd075e423-ac8a-4e1a-8483-a16a2b494725', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('2364bd14-c6ae-4417-989a-47dcbcd94555', 'd075e423-ac8a-4e1a-8483-a16a2b494725', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('8f1863d9-0e94-4694-ab2a-631144533733', '7aa9e3d6-97fb-46ce-a66f-cbee3117976b', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
       ('1a244a89-9681-4c15-ac51-8cedda637fc0', 'aa7582f2-ec90-4949-a519-135b0968c9b6', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
