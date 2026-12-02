package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RegistrationJpaAdapterIT extends ITBase {

    private static final String BUSINESS_PARTNER_ID1 = "10000012345";
    private static final String BUSINESS_PARTNER_ID2 = "10000067890";
    private static final String BUSINESS_PARTNER_ID3 = "10000055555";
    private static final String COMPANY_NAME = "Melterri Watches SA";
    private static final long LEGACY_OWNER_SEQUENCE_NUMBER1 = 12395L;
    private static final long LEGACY_OWNER_SEQUENCE_NUMBER2 = 12396L;
    private static final long LEGACY_OWNER_SEQUENCE_NUMBER3 = 12397L;
    private static final String CHARACTERS_COMBINATION1 = "abc";
    private static final String CHARACTERS_COMBINATION2 = "def";
    private static final String NUMBERS_COMBINATION1 = "123";
    private static final String NUMBERS_COMBINATION2 = "456";

    private final RegistrationJpaAdapter adapterUnderTest;
    private final RegistrationJpaRepository registrationJpaRepository;
    private final JdbcTemplate jdbcTemplate;

    @Test
    void store_whenStoredWithExpiryNotificationFields_thenFieldsArePersisted() {
        final LocalDateTime warningSentAt = LocalDateTime.of(2025, 1, 15, 10, 0);
        final LocalDateTime noticeSentAt = LocalDateTime.of(2025, 3, 1, 10, 0);
        final var registration = RegistrationGenerator.generateAsLicence(
                r -> r.expirationWarningSentAt(warningSentAt).expirationNoticeSentAt(noticeSentAt));

        final var created = adapterUnderTest.store(registration);

        final var found = registrationJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(found.getExpirationWarningSentAt()).isEqualTo(warningSentAt);
        assertThat(found.getExpirationNoticeSentAt()).isEqualTo(noticeSentAt);
    }

    @Test
    void store_whenStoredWithoutExpiryNotificationFields_thenFieldsAreNull() {
        final var registration = RegistrationGenerator.generateAsLicence();

        final var created = adapterUnderTest.store(registration);

        final var found = registrationJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(found.getExpirationWarningSentAt()).isNull();
        assertThat(found.getExpirationNoticeSentAt()).isNull();
    }

    @Test
    void store_whenStoredWithSetSequenceNumber_thenSetPassedSequenceNumber() {
        final long expectedShabSequenceNumber = 4932;
        final var registration = RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(expectedShabSequenceNumber));

        final var created = adapterUnderTest.store(registration);

        final var foundRegistration = registrationJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(foundRegistration.getId()).isEqualTo(created.getId());
        assertThat(foundRegistration.getShabSequenceNumber()).isEqualTo(expectedShabSequenceNumber);
        assertThat(foundRegistration.getBusinessPartner().getId()).isEqualTo(registration.getBusinessPartner().getId());
        assertThat(foundRegistration.getBusinessId()).isEqualTo(registration.getBusinessId());
    }

    @Test
    void getById_whenRegistrationExists_thenReturnRegistration() {
        final var existingRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence());

        final var foundRegistration = adapterUnderTest.getById(existingRegistration.getId());

        assertThat(foundRegistration).isPresent();
        assertThat(foundRegistration.get().getId()).isEqualTo(existingRegistration.getId());
    }

    @Test
    void getById_whenRegistrationDoesNotExist_thenReturnEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsLicence());

        final var foundRegistration = adapterUnderTest.getById(UUID.randomUUID());

        assertThat(foundRegistration).isEmpty();
    }

    @Test
    void getAll_whenRegistrationsExist_thenReturnRegistrations() {
        final var existingLicence = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var existingMark = storageHelper.store(RegistrationGenerator.generateAsMark());

        assertThat(adapterUnderTest.getAll()).satisfiesExactlyInAnyOrder(
                registration -> assertThat(registration.getId()).isEqualTo(existingLicence.getId()),
                registration -> assertThat(registration.getId()).isEqualTo(existingMark.getId())
        );
    }

    @Test
    void getAll_whenNoRegistrationsExist_thenReturnEmpty() {
        assertThat(adapterUnderTest.getAll()).isEmpty();
    }

    @Test
    void getAllById_whenRegistrationsExist_thenReturnRegistrations() {
        final var existingLicence = storageHelper.store(RegistrationGenerator.generateAsLicence());
        final var existingMark = storageHelper.store(RegistrationGenerator.generateAsMark());
        storageHelper.store(RegistrationGenerator.generateAsLicence());
        storageHelper.store(RegistrationGenerator.generateAsMark());
        assertThat(adapterUnderTest.getAllById(List.of(existingLicence.getId(), existingMark.getId()))).satisfiesExactlyInAnyOrder(
                registration -> assertThat(registration.getId()).isEqualTo(existingLicence.getId()),
                registration -> assertThat(registration.getId()).isEqualTo(existingMark.getId())
        );
    }

    @Test
    void getAllById_whenRegistrationsDontExist_thenReturnEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsLicence());
        storageHelper.store(RegistrationGenerator.generateAsMark());

        assertThat(adapterUnderTest.getAllById(List.of(UUID.randomUUID()))).isEmpty();
    }

    @Test
    void findAllRegisteredBetweenYears_whenRegistrationsExistInRange_thenReturnRegistrations() {
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2020, 12, 31))));
        final var registration2021 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.registeredOn(LocalDate.of(2021, 1, 1))));
        final var registration2023 = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2023, 12, 31))));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2024, 1, 1))));

        final var results = adapterUnderTest.findAllRegisteredBetweenYears(2021, 2024);

        assertThat(results)
                .hasSize(2)
                .satisfiesExactlyInAnyOrder(
                        registration -> assertThat(registration.getId()).isEqualTo(registration2021.getId()),
                        registration -> assertThat(registration.getId()).isEqualTo(registration2023.getId())
                );
    }

    @Test
    void findAllRegisteredBetweenYears_whenNoRegistrationsExistInRange_thenReturnEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2020, 6, 15))));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.registeredOn(LocalDate.of(2024, 3, 10))));

        final var results = adapterUnderTest.findAllRegisteredBetweenYears(2021, 2024);

        assertThat(results).isEmpty();
    }

    @Test
    void findAllRegisteredBetweenYears_whenNoRegistrationsExist_thenReturnEmpty() {
        final var results = adapterUnderTest.findAllRegisteredBetweenYears(2020, 2025);

        assertThat(results).isEmpty();
    }

    @Test
    void findAllRegisteredBetweenYears_whenFromYearIsInclusiveAndToYearIsExclusive_thenReturnCorrectResults() {
        final var registrationAtStart = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2021, 1, 1))));
        final var registrationAtEnd = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.registeredOn(LocalDate.of(2023, 12, 31))));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2024, 1, 1))));

        final var results = adapterUnderTest.findAllRegisteredBetweenYears(2021, 2024);

        assertThat(results)
                .hasSize(2)
                .satisfiesExactlyInAnyOrder(
                        registration -> assertThat(registration.getId()).isEqualTo(registrationAtStart.getId()),
                        registration -> assertThat(registration.getId()).isEqualTo(registrationAtEnd.getId())
                );
    }


    @Test
    void search_whenRegisteredOnIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .registeredOnStartDate(LocalDate.of(2025, 6, 6))
                .registeredOnEndDate(LocalDate.of(2025, 6, 10))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(3)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(4).getId(), savedRegistrations.get(1).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void search_whenStatusIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .registrationStatus(RegistrationStatus.ACTIVE)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(3)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(0).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(1).getId());
    }

    @Test
    void search_whenOwnerBusinessPartnerIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .owner(BUSINESS_PARTNER_ID2.substring(5)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(1)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(1).getId());
    }

    @Test
    void search_whenOwnerBusinessPartnerIsSetAndWildcardMatchesNames_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .owner("melter") // case-insensitive match for names of BP1 and BP2
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.getFirst().getId(), savedRegistrations.get(1).getId());
    }

    @ParameterizedTest(name = "Owner search for {0}")
    @CsvSource({"'melterri watches sa', 0", "'MARK MELTERS', 1"})
    void givenCompanyAndPersonOwners_whenSearchingByDisplayName_thenReturnOnlyMatchingRegistration(
            final String owner, final int expectedPosition) {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .owner(owner)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results).map(Registration::getId).containsExactly(savedRegistrations.get(expectedPosition).getId());
    }

    @Test
    void givenLegacyOwner_whenSearchingByPartialName_thenReturnOnlyMatchingRegistration() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .owner("VIERA LEG")
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results).map(Registration::getId).containsExactly(savedRegistrations.get(3).getId());
    }

    @Test
    void givenDifferentLegacyNameOnOnboardedPartner_whenSearchingByLegacyName_thenReturnNoRegistration() {
        storeRegistrations();
        final String legacyName = "Obsolete name on Datahub partner";
        jdbcTemplate.update("UPDATE business_partner SET name = ? WHERE id = ?", legacyName, BUSINESS_PARTNER_ID2);

        final var results = adapterUnderTest.search(input -> input
                .owner(legacyName)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results).isEmpty();
    }

    @Test
    void search_whenOwnerLegacyOwnerSequenceNumberIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .owner(String.valueOf(LEGACY_OWNER_SEQUENCE_NUMBER1).substring(3)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(1)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId());
    }

    @Test
    void search_whenCharactersCombinationIsSetAndIsCaseInsensitive_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .charactersCombination(CHARACTERS_COMBINATION1.substring(1).toUpperCase()) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(2)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void search_whenNumbersCombinationIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .numbersCombination(NUMBERS_COMBINATION2.substring(1)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(2)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void search_whenMarkDescriptorIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkdescriptors = storeMarkDescriptors(savedRegistrations);

        final var results = adapterUnderTest.search(input -> input
                .markDescriptorId(savedMarkdescriptors.getFirst().getId())
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(2)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void givenMultipleMarkDescriptorIds_whenSearch_thenReturnsDistinctRegistrationsMatchingAnyDescriptor() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkdescriptors = storeMarkDescriptors(savedRegistrations);

        final var results = adapterUnderTest.search(input -> input
                .markDescriptorIds(List.of(savedMarkdescriptors.getFirst().getId(), savedMarkdescriptors.get(2).getId()))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results.getTotalElements()).isEqualTo(3);
        assertThat(results)
                .hasSize(3)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void search_whenMarkFrameIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkFrames = storeMarkFrames(savedRegistrations);

        final var results = adapterUnderTest.search(input -> input
                .markFrameId(savedMarkFrames.getFirst().getId())
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(2)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void givenMultipleMarkFrameIds_whenSearch_thenReturnsDistinctRegistrationsMatchingAnyFrame() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkFrames = storeMarkFrames(savedRegistrations);

        final var results = adapterUnderTest.search(input -> input
                .markFrameIds(List.of(savedMarkFrames.getFirst().getId(), savedMarkFrames.get(2).getId()))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results.getTotalElements()).isEqualTo(3);
        assertThat(results)
                .hasSize(3)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void givenMarkDescriptorIdsAndMarkFrameIds_whenSearch_thenReturnsRegistrationsMatchingBothFiltersWithAndLogic() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkdescriptors = storeMarkDescriptors(savedRegistrations);
        final var savedMarkFrames = storeMarkFrames(savedRegistrations);

        final var results = adapterUnderTest.search(input -> input
                .markDescriptorIds(List.of(savedMarkdescriptors.getFirst().getId()))
                .markFrameIds(List.of(savedMarkFrames.get(2).getId()))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results)
                .hasSize(1)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(4).getId());
    }

    @Test
    void search_whenBusinessIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .businessId(savedRegistrations.getFirst().getBusinessId())
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(1)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.getFirst().getId());
    }

    @Test
    void search_whenBusinessIdIsSetAndMatchingAsWildcard_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .businessId("31")
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.getFirst().getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void search_whenBusinessPartnerIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .businessPartnerId(BUSINESS_PARTNER_ID1)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.getFirst().getId());
    }

    @Test
    void search_whenSortIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .sortColumn("businessId")
                .sortAsc(false)
                .pageIndex(0)
                .pageSize(20));

        assertThat(results)
                .hasSize(6)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(5).getId(), savedRegistrations.get(4).getId(),
                                 savedRegistrations.get(2).getId(), savedRegistrations.get(1).getId(), savedRegistrations.getFirst().getId());
    }

    @Test
    void search_whenPageIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = adapterUnderTest.search(input -> input
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(1)
                .pageSize(2));

        assertThat(results)
                .hasSize(2)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(4).getId(), savedRegistrations.get(1).getId());
    }

    @Test
    void search_whenFilterForMarkTypeIsSetAndTheTypeIsNotIncludedInTheResult_thenReturnRightResults() {
        storeRegistrations();
        final List<RegistrationDetailType> typeList = List.of(LicenceType.ASSAYER_LICENCE, MarkType.COLLECTIVE_RESPONSIBILITY_MARK);
        final var results = adapterUnderTest.search(input -> input
                .markAndLicenceTypes(typeList)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(10));

        assertThat(results).isEmpty();
    }

    @Test
    void search_whenFilterForMarkTypeIsSetAndTheTypeIsIncludedInTheResult_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final List<RegistrationDetailType> typeList = List.of(MarkType.RESPONSIBILITY_MARK);
        final var results = adapterUnderTest.search(input -> input
                .markAndLicenceTypes(typeList)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(10));

        assertThat(results)
                .hasSize(3)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void search_whenFilterForMarkAndLicenceTypeIsSetAndTheTypeIsIncludedInTheResult_thenReturnRightResults() {
        storeRegistrations();
        final List<RegistrationDetailType> typeList = List.of(
                MarkType.RESPONSIBILITY_MARK,
                LicenceType.MELTERS_LICENCE);
        final var results = adapterUnderTest.search(input -> input
                .markAndLicenceTypes(typeList)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(10));

        assertThat(results)
                .hasSize(6);
    }

    @Test
    void search_whenFilterRegistrationTypeMark_thenReturnRightResults() {
        final List<Registration> savedRegistrations = storeRegistrations();
        final var results = adapterUnderTest.search(input -> input
                .registrationType(RegistrationType.MARK)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(10));

        assertThat(results.getContent())
                .hasSize(3)
                .map(Registration::getId)
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenPurchaseRegistrationDueTodayAndActive_thenReturnRegistration() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_001")));
        final var due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).extracting(Registration::getId).containsExactly(due.getId());
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenMeltersLicenceDueTodayAndActive_thenReturnRegistration() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_006")));
        final var due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.MELTERS_LICENCE)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).extracting(Registration::getId).containsExactly(due.getId());
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenAssayerLicenceDueTodayAndActive_thenReturnRegistration() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_007")));
        final var due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.ASSAYER_LICENCE)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).extracting(Registration::getId).containsExactly(due.getId());
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenAdditionalLicenceForTradingInBankingDueTodayAndActive_thenReturnRegistration() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_008")));
        final var due = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).extracting(Registration::getId).containsExactly(due.getId());
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenDueInFuture_thenReturnEmpty() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_002")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now().plusDays(1))));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).isEmpty();
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenLicenceTypeNotEligibleForSurveillance_thenReturnEmpty() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_003")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).isEmpty();
    }

    @Test
    void findActiveLicenceRegistrationsDueForSurveillance_whenDeactivated_thenReturnEmpty() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_004")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(bp)
                .nextSurveillanceDueOn(LocalDate.now())
                .deletedOn(LocalDate.now())));

        final var results = adapterUnderTest.findActiveLicenceRegistrationsDueForSurveillance(LocalDate.now());

        assertThat(results).isEmpty();
    }

    @Test
    void findAllActiveByBusinessPartnerId_whenBusinessPartnerHasActiveRegistrations_thenReturnRegistrations() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_005")));
        final var otherBp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_006")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.businessPartner(bp)));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.businessPartner(bp)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.businessPartner(otherBp)));

        final var results = adapterUnderTest.findAllActiveByBusinessPartnerId(bp.getId());

        assertThat(results).extracting(Registration::getId).containsExactlyInAnyOrder(licence.getId(), mark.getId());
    }

    @Test
    void findAllActiveByBusinessPartnerId_whenRegistrationDeactivated_thenReturnEmpty() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_SURV_007")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.businessPartner(bp).deletedOn(LocalDate.now())));

        final var results = adapterUnderTest.findAllActiveByBusinessPartnerId(bp.getId());

        assertThat(results).isEmpty();
    }

    @Test
    void getEligibleBusinessPartnerIds_whenMatchingActiveAndExpiredRegistrationsExist_thenReturnDistinctMatchingIds() {
        final var melter = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("1234567890")));
        final var assayer = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("0987654321")));
        final var expired = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("1111111111")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .businessPartner(melter)
                .licenceType(LicenceType.MELTERS_LICENCE)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .businessPartner(melter)
                .licenceType(LicenceType.MELTERS_LICENCE)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .businessPartner(assayer)
                .licenceType(LicenceType.ASSAYER_LICENCE)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .businessPartner(expired)
                .licenceType(LicenceType.MELTERS_LICENCE)
                .expiresOn(LocalDate.now().minusDays(1))));

        final var results = adapterUnderTest.getEligibleBusinessPartnerIds(List.of(LicenceType.MELTERS_LICENCE, LicenceType.ASSAYER_LICENCE));

        assertThat(results).containsExactlyInAnyOrder("1234567890", "0987654321");
    }

    @Test
    void getEligibleBusinessPartnerIds_whenAgreementTypeIsRequested_thenReturnEmpty() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("1234567890")));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r
                .businessPartner(businessPartner)
                .licenceType(LicenceType.MELTERS_LICENCE)));

        final var results = adapterUnderTest.getEligibleBusinessPartnerIds(List.of(AgreementType.AGREEMENT_TYPE_ONE));

        assertThat(results).isEmpty();
    }

    private List<Registration> storeRegistrations() {
        storageHelper.storeAll(
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID1).companyName(COMPANY_NAME)),
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID2).companyName(null).legalForm(null)
                        .personFirstName("Mark").personLastName("Melters")),
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID3).companyName(null).legalForm(null)
                        .personFirstName("Michael").personLastName("Scott")));

        final var legacyOwners = storageHelper.storeAll(
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(LEGACY_OWNER_SEQUENCE_NUMBER1).name("Riviera Legacy")),
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(LEGACY_OWNER_SEQUENCE_NUMBER2)),
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(LEGACY_OWNER_SEQUENCE_NUMBER3)));

        return storageHelper.storeAll(
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 4))
                        .deletedOn(null)
                        .expiresOn(null)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(1031L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 7))
                        .deletedOn(null)
                        .expiresOn(null)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID2).orElseThrow())
                        .shabSequenceNumber(2000L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 12))
                        .deletedOn(LocalDate.MIN)
                        .expiresOn(null)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID3).orElseThrow())
                        .shabSequenceNumber(6000L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 2))
                        .deletedOn(LocalDate.MIN)
                        .expiresOn(null)
                        .legacyOwner(legacyOwners.getFirst())
                        .charactersCombination(CHARACTERS_COMBINATION1)
                        .numbersCombination(NUMBERS_COMBINATION1)
                        .shabSequenceNumber(5000L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 6))
                        .deletedOn(null)
                        .expiresOn(null)
                        .legacyOwner(legacyOwners.get(1))
                        .charactersCombination(CHARACTERS_COMBINATION1)
                        .numbersCombination(NUMBERS_COMBINATION2)
                        .shabSequenceNumber(3100L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 10))
                        .deletedOn(LocalDate.MIN)
                        .expiresOn(null)
                        .legacyOwner(legacyOwners.get(2))
                        .charactersCombination(CHARACTERS_COMBINATION2)
                        .numbersCombination(NUMBERS_COMBINATION2)
                        .shabSequenceNumber(4000L)));
    }

    private List<MarkDescriptor> storeMarkDescriptors(final List<Registration> registrations) {
        final var markDescriptors = storageHelper.storeAll(MarkDescriptorGenerator.generate(), MarkDescriptorGenerator.generate(), MarkDescriptorGenerator.generate());
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.getFirst(), (MarkRegistration) registrations.get(3)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.getFirst(), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(1), (MarkRegistration) registrations.get(3)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(1), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(1), (MarkRegistration) registrations.get(5)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(2), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(2), (MarkRegistration) registrations.get(5)));

        return markDescriptors;
    }

    private List<MarkFrame> storeMarkFrames(final List<Registration> registrations) {
        final var markFrames = storageHelper.storeAll(MarkFrameGenerator.generate(), MarkFrameGenerator.generate(), MarkFrameGenerator.generate());
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.getFirst(), (MarkRegistration) registrations.get(3)));
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.getFirst(), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.get(1), (MarkRegistration) registrations.get(3)));
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.get(1), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.get(1), (MarkRegistration) registrations.get(5)));
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.get(2), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkFrameToMarkRegistration.createNew(markFrames.get(2), (MarkRegistration) registrations.get(5)));

        return markFrames;
    }
}
