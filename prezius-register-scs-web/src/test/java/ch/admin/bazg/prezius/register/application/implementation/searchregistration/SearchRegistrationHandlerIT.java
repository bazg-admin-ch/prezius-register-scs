package ch.admin.bazg.prezius.register.application.implementation.searchregistration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchRegistrationsUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SearchRegistrationHandlerIT extends ITBase {
    
    private static final String BUSINESS_PARTNER_ID1 = "10000012345";
    private static final String BUSINESS_PARTNER_ID2 = "10000067890";
    private static final String BUSINESS_PARTNER_ID3 = "10000055555";
    private static final long LEGACY_OWNER_SEQUENCE_NUMBER1 = 12395L;
    private static final long LEGACY_OWNER_SEQUENCE_NUMBER2 = 12396L;
    private static final long LEGACY_OWNER_SEQUENCE_NUMBER3 = 12397L;
    private static final String CHARACTERS_COMBINATION1 = "abc";
    private static final String CHARACTERS_COMBINATION2 = "def";
    private static final String NUMBERS_COMBINATION1 = "123";
    private static final String NUMBERS_COMBINATION2 = "456";

    private final SearchRegistrationHandler handlerUnderTest;

    @Test
    void whenFF4388IsDisabled_thenFilterOutNewLicenceTypes() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.MARSCHA_4388_SYNC_LICENCE_TYPES);
        storageHelper.storeAll(
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID1)));
        final var savedRegistrations = storageHelper.storeAll(
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .licenceType(LicenceType.MELTERS_LICENCE)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(1L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .licenceType(LicenceType.PURCHASE_LICENCE)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(2L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .licenceType(LicenceType.PURCHASE_REGISTRATION)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(3L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(4L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .markType(MarkType.ASSAYERS_MARK)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(5L))
                );

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                                                                                    .pageIndex(0)
                                                                                    .pageSize(20)
                                                                                    .build());

        assertThat(results)
                .hasSize(2)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.getFirst().getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void whenRegisteredOnIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .registeredOnStartDate(LocalDate.of(2025, 6, 6))
                .registeredOnEndDate(LocalDate.of(2025, 6, 10))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(3)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(4).getId(), savedRegistrations.get(1).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void whenStatusIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .registrationStatus(RegistrationStatus.ACTIVE)
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(3)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(0).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(1).getId());
    }

    @Test
    void whenOwnerPartsOfBusinessPartnerIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .owner(BUSINESS_PARTNER_ID2.substring(5)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(1).getId());
    }

    @Test
    void whenOwnerEntireBusinessPartnerIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input
                                                            .builder()
                                                            .owner(BUSINESS_PARTNER_ID2)
                                                            .sortColumn("registeredOn")
                                                            .sortAsc(true)
                                                            .pageIndex(0)
                                                            .pageSize(20)
                                                            .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(1).getId());
    }

    @Test
    void whenOwnerPartsOfLegacyOwnerSequenceNumberIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .owner(String.valueOf(LEGACY_OWNER_SEQUENCE_NUMBER1).substring(3)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId());
    }

    @Test
    void whenOwnerEntireLegacyOwnerSequenceNumberIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input
                                                            .builder()
                                                            .owner(String.valueOf(LEGACY_OWNER_SEQUENCE_NUMBER1))
                                                            .sortColumn("registeredOn")
                                                            .sortAsc(true)
                                                            .pageIndex(0)
                                                            .pageSize(20)
                                                            .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId());
    }

    @Test
    void whenCharactersCombinationIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .charactersCombination(CHARACTERS_COMBINATION1.substring(1)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(2)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void whenNumbersCombinationIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .numbersCombination(NUMBERS_COMBINATION2.substring(1)) // we use a substring to test the LIKE in the JPA query
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(2)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void whenMarkDescriptorIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkdescriptors = storeMarkDescriptors(savedRegistrations);

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .markDescriptorId(savedMarkdescriptors.getFirst().getId())
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(2)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void givenMultipleMarkDescriptorIds_whenSearch_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkdescriptors = storeMarkDescriptors(savedRegistrations);

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .markDescriptorIds(List.of(savedMarkdescriptors.getFirst().getId(), savedMarkdescriptors.get(2).getId()))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(3)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void whenMarkFrameIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkFrames = storeMarkFrames(savedRegistrations);

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .markFrameId(savedMarkFrames.getFirst().getId())
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(2)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId());
    }

    @Test
    void givenMultipleMarkFrameIds_whenSearch_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkFrames = storeMarkFrames(savedRegistrations);

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .markFrameIds(List.of(savedMarkFrames.getFirst().getId(), savedMarkFrames.get(2).getId()))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(3)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(3).getId(), savedRegistrations.get(4).getId(), savedRegistrations.get(5).getId());
    }

    @Test
    void givenMarkDescriptorIdsAndMarkFrameIds_whenSearch_thenReturnCombinedResultsWithAnd() {
        final var savedRegistrations = storeRegistrations();
        final var savedMarkdescriptors = storeMarkDescriptors(savedRegistrations);
        final var savedMarkFrames = storeMarkFrames(savedRegistrations);

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .markDescriptorIds(List.of(savedMarkdescriptors.getFirst().getId()))
                .markFrameIds(List.of(savedMarkFrames.get(2).getId()))
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(4).getId());
    }

    @Test
    void whenBusinessIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .businessId(savedRegistrations.getFirst().getBusinessId())
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.getFirst().getId());
    }

    @Test
    void search_whenBusinessPartnerIdIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .businessPartnerId(BUSINESS_PARTNER_ID1)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(1)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.getFirst().getId());
    }

    @Test
    void whenSortIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .sortColumn("businessId")
                .sortAsc(false)
                .pageIndex(0)
                .pageSize(20)
                .build());

        assertThat(results)
                .hasSize(6)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(2).getId(), savedRegistrations.get(3).getId(), savedRegistrations.get(5).getId(), savedRegistrations.get(4).getId(),
                        savedRegistrations.get(1).getId(), savedRegistrations.getFirst().getId());
    }

    @Test
    void whenPageIsSet_thenReturnRightResults() {
        final var savedRegistrations = storeRegistrations();

        final var results = handlerUnderTest.search(SearchRegistrationsUseCase.Input.builder()
                .sortColumn("registeredOn")
                .sortAsc(true)
                .pageIndex(1)
                .pageSize(2)
                .build());

        assertThat(results)
                .hasSize(2)
                .map(output -> output.registration().getId())
                .containsExactly(savedRegistrations.get(4).getId(), savedRegistrations.get(1).getId());
    }

    private List<Registration> storeRegistrations() {
        storageHelper.storeAll(
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID1)),
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID2)),
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(BUSINESS_PARTNER_ID3)));

        final var legacyOwners = storageHelper.storeAll(
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(LEGACY_OWNER_SEQUENCE_NUMBER1)),
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(LEGACY_OWNER_SEQUENCE_NUMBER2)),
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(LEGACY_OWNER_SEQUENCE_NUMBER3)));

        return storageHelper.storeAll(
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 4))
                        .deletedOn(null)
                        .expiresOn(null)
                        .licenceType(LicenceType.MELTERS_LICENCE)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID1).orElseThrow())
                        .shabSequenceNumber(1L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 7))
                        .deletedOn(null)
                        .expiresOn(null)
                        .licenceType(LicenceType.PURCHASE_REGISTRATION)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID2).orElseThrow())
                        .shabSequenceNumber(2L)),
                RegistrationGenerator.generateAsLicence(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 12))
                        .deletedOn(LocalDate.MIN)
                        .expiresOn(null)
                        .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                        .businessPartner(onboardedBusinessPartnerJpaRepository.findById(BUSINESS_PARTNER_ID3).orElseThrow())
                        .shabSequenceNumber(6L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 2))
                        .deletedOn(LocalDate.MIN)
                        .expiresOn(null)
                        .legacyOwner(legacyOwners.getFirst())
                        .charactersCombination(CHARACTERS_COMBINATION1)
                        .numbersCombination(NUMBERS_COMBINATION1)
                        .shabSequenceNumber(5L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 6))
                        .deletedOn(null)
                        .expiresOn(null)
                        .legacyOwner(legacyOwners.get(1))
                        .charactersCombination(CHARACTERS_COMBINATION1)
                        .numbersCombination(NUMBERS_COMBINATION2)
                        .shabSequenceNumber(3L)),
                RegistrationGenerator.generateAsMark(registration -> registration
                        .registeredOn(LocalDate.of(2025, 6, 10))
                        .deletedOn(LocalDate.MIN)
                        .expiresOn(null)
                        .legacyOwner(legacyOwners.get(2))
                        .charactersCombination(CHARACTERS_COMBINATION2)
                        .numbersCombination(NUMBERS_COMBINATION2)
                        .shabSequenceNumber(4L)));
    }

    private List<MarkDescriptor> storeMarkDescriptors(List<Registration> registrations) {
        var markDescriptors = storageHelper.storeAll(MarkDescriptorGenerator.generate(), MarkDescriptorGenerator.generate(), MarkDescriptorGenerator.generate());
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.getFirst(), (MarkRegistration) registrations.get(3)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.getFirst(), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(1), (MarkRegistration) registrations.get(3)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(1), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(1), (MarkRegistration) registrations.get(5)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(2), (MarkRegistration) registrations.get(4)));
        storageHelper.storeAll(MarkDescriptorToMarkRegistration.createNew(markDescriptors.get(2), (MarkRegistration) registrations.get(5)));

        return markDescriptors;
    }

    private List<MarkFrame> storeMarkFrames(List<Registration> registrations) {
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
