UPDATE business_partner
SET company_name = 'Swiss Precision Ltd'
WHERE id = 'BP_TEST_001' AND company_name IS NULL AND person_first_name IS NULL AND person_last_name IS NULL;

UPDATE business_partner
SET company_name = 'Alpine Watches SA'
WHERE id = 'BP_TEST_002' AND company_name IS NULL AND person_first_name IS NULL AND person_last_name IS NULL;

UPDATE business_partner
SET legal_form = 'BH'
WHERE id = 'BP_TEST_001' AND company_name = 'Swiss Precision Ltd' AND legal_form IS NULL;

UPDATE business_partner
SET legal_form = 'AB'
WHERE id = 'BP_TEST_002' AND company_name = 'Alpine Watches SA' AND legal_form IS NULL;
