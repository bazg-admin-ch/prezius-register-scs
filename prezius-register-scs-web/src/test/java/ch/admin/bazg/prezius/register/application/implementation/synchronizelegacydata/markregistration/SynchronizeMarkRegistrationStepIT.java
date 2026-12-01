package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markregistration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static ch.admin.bazg.prezius.common.domain.register.MarkType.ASSAYERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.INDIVIDUAL_MELTERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.MELTERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.RESPONSIBILITY_MARK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("java:S8694")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeMarkRegistrationStepIT extends ITBase {

    @MockitoBean
    private GetZeichenPort getZeichenPort;

    @Autowired
    private SynchronizeMarkRegistrationStep stepUnderTest;

    @MockitoSpyBean
    SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;

    @MockitoSpyBean
    SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;

    @Test
    void fetchLegacyEntities_shouldReturnZeichenList() {
        // Given
        final List<Zeichen> existingZeichen = List.of(zeichenGenerator.generate(), zeichenGenerator.generate());
        when(getZeichenPort.findAllById(anyList())).thenReturn(existingZeichen);

        // When
        final List<Zeichen> result = stepUnderTest.fetchLegacyEntities(List.of(new ZeichenCompositeKey(1L, 1), new ZeichenCompositeKey(2L, 2)));

        // Then
        assertThat(result).isEqualTo(existingZeichen);
        verify(getZeichenPort).findAllById(List.of(new ZeichenCompositeKey(1L, 1), new ZeichenCompositeKey(2L, 2)));
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedMarkRegistrations() {
        // Given
        final var zeichenId1 = new ZeichenCompositeKey(6L, 2);
        final var zeichenId2 = new ZeichenCompositeKey(6L, 3);
        final var zeichenId3 = new ZeichenCompositeKey(945L, 1);
        final var zeichenIdNoMarkRegistration = new ZeichenCompositeKey(6L, 4);
        final var markRegistration1 = storageHelper.store(RegistrationGenerator.generateAsMark(lo -> lo
                .shabSequenceNumber(zeichenId1.seqNr())
                .markType(INDIVIDUAL_MELTERS_MARK)));
        final var markRegistration2 = storageHelper.store(RegistrationGenerator.generateAsMark(
                lo -> lo
                        .shabSequenceNumber(zeichenId2.seqNr())
                        .markType(ASSAYERS_MARK)));
        final var markRegistration3 = storageHelper.store(RegistrationGenerator.generateAsMark(
                lo -> lo
                        .shabSequenceNumber(zeichenId3.seqNr())
                        .markType(RESPONSIBILITY_MARK)));

        // When
        final Map<ZeichenCompositeKey, MarkRegistration> result = stepUnderTest.fetchPreziusEntitiesMap(List.of(zeichenId1, zeichenId2, zeichenId3, zeichenIdNoMarkRegistration));

        // Then
        assertThat(result).hasSize(3);
        assertThat(result.get(zeichenId1).getId()).isEqualTo(markRegistration1.getId());
        assertThat(result.get(zeichenId2).getId()).isEqualTo(markRegistration2.getId());
        assertThat(result.get(zeichenId3).getId()).isEqualTo(markRegistration3.getId());
        assertThat(result.get(zeichenIdNoMarkRegistration)).isNull();
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewMarkRegistration() {
        // Given
        final long inhaberSequenceNumber = 56L;
        final var storedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final String characterCombination = "F H O";
        final String numberCombination = "0 0 7";
        final var erhabenState = Zeichen.ErhabenState.J;
        final LocalDate appliedOn = LocalDate.of(2024, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2024, 1, 15);
        final LocalDate validFrom = LocalDate.of(2024, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2024, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2024, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2024, 3, 17);
        final String remark = "Test Remark Mark";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(1)
                        .kM(1)
                        .inhSeqNr(inhaberSequenceNumber)
                        .buKombi(characterCombination)
                        .zaKombi(numberCombination)
                        .erhaben(erhabenState)
                        .eingang(appliedOn)
                        .eintrag(registeredOn)
                        .gueltAb(validFrom)
                        .erneuDat(lastRenewalOn)
                        .verfall(expiresOn)
                        .geloescht(deletedOn)
                        .bemerkung(remark)
                        .dc(createdAt)
                        .dm(modifiedAt));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(sequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(MarkType.COLLECTIVE_RESPONSIBILITY_MARK);
        assertThat(foundMarkRegistration.getBusinessId()).isEqualTo("PMCM-004786");
        assertThat(foundMarkRegistration.getBusinessPartner()).isNull();
        assertThat(foundMarkRegistration.getLegacyOwner().getId()).isEqualTo(storedLegacyOwner.getId());
        assertThat(foundMarkRegistration.getPdfDocumentId()).isNotNull();
        assertThat(foundMarkRegistration.isElevated()).isEqualTo(erhabenState.isElevated());
        assertThat(foundMarkRegistration.getNumbersCombination()).isEqualTo(numberCombination);
        assertThat(foundMarkRegistration.getCharactersCombination()).isEqualTo(characterCombination);
        assertThat(foundMarkRegistration.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(foundMarkRegistration.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(foundMarkRegistration.getValidFrom()).isEqualTo(validFrom);
        assertThat(foundMarkRegistration.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(foundMarkRegistration.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(foundMarkRegistration.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(foundMarkRegistration.getRemark()).isEqualTo(remark);
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId()))
                .extracting("comment")
                .containsExactly(remark);
        assertThat(foundMarkRegistration.getCreatedAt()).isEqualTo(LocalDateTime.of(createdAt, LocalTime.of(0, 0, 0)));
        assertThat(foundMarkRegistration.getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
        assertThat(foundMarkRegistration.getMarkDescriptorToMarkRegistrationSet()).isEmpty();
        assertThat(foundMarkRegistration.getMarkFrameToMarkRegistrationSet()).isEmpty();

        assertThat(markFrameToMarkRegistrationJpaRepository.count()).isZero();
        assertThat(markDescriptorToMarkRegistrationJpaRepository.count()).isZero();
    }

    @Test
    void whenLicenceRegistrationCreated_thenRegistrationUpdateEventPortIsCalled() {
        // Given
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final String characterCombination = "F H O";
        final String numberCombination = "0 0 7";
        final var erhabenState = Zeichen.ErhabenState.J;
        final LocalDate appliedOn = LocalDate.of(2024, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2024, 1, 15);
        final LocalDate validFrom = LocalDate.of(2024, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2024, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2024, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2024, 3, 17);
        final String remark = "Test Remark Mark";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(1)
                        .kM(1)
                        .inhSeqNr(inhaberSequenceNumber)
                        .buKombi(characterCombination)
                        .zaKombi(numberCombination)
                        .erhaben(erhabenState)
                        .eingang(appliedOn)
                        .eintrag(registeredOn)
                        .gueltAb(validFrom)
                        .erneuDat(lastRenewalOn)
                        .verfall(expiresOn)
                        .geloescht(deletedOn)
                        .bemerkung(remark)
                        .dc(createdAt)
                        .dm(modifiedAt));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(any(), isNull(), eq(false));
    }

    @Test
    void createNewPreziusEntity_whenLegacyOwnerCouldNotBeFound_thenThrowException() {
        // Given
        final var zeichen = zeichenGenerator.generate(inh -> inh.seqNr(4786L));

        // When / Then
        assertThrows(SynchronizationInconsistencyException.class, () -> stepUnderTest.createNewPreziusEntity(zeichen));
    }

    @Test
    void createNewPreziusEntity_whenLegacyOwnerHasMatchedBusinessPartner_thenCreateMarkRegistrationWithBusinessPartnerId() {
        // Given
        final long inhaberSequenceNumber = 56L;
        final long zeichenSequenceNumber = 4786L;
        final String onboardedBusinessPartnerId = "5435787636";
        final var onboardedBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(onboardedBusinessPartnerId)));
        final var storedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo
                .legacySequenceNumber(inhaberSequenceNumber)
                .matchedBusinessPartner(onboardedBusinessPartner)));
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(zeichenSequenceNumber)
                        .typ(4)
                        .inhSeqNr(inhaberSequenceNumber));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(zeichenSequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(zeichenSequenceNumber);
        assertThat(foundMarkRegistration.getBusinessId()).isEqualTo("PMMM-004786");
        assertThat(foundMarkRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(MELTERS_MARK);
        assertThat(foundMarkRegistration.getBusinessPartner().getId()).isEqualTo(onboardedBusinessPartnerId);
        assertThat(foundMarkRegistration.getLegacyOwner().getId()).isEqualTo(storedLegacyOwner.getId());
    }

    @Test
    void createNewPreziusEntity_whenErhabenIsNull_thenSetElevatedToFalse() {
        // Given
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final var zeichen = zeichenGenerator.generate(inh -> inh
                .seqNr(sequenceNumber)
                .erhaben(null)
                .inhSeqNr(inhaberSequenceNumber));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(sequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.isElevated()).isFalse();
    }

    @Test
    void createNewPreziusEntity_whenBemerkungIsNull_thenDoNotCreateRegistrationComment() {
        // Given
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final var zeichen = zeichenGenerator.generate(inh -> inh
                .seqNr(sequenceNumber)
                .bemerkung(null)
                .inhSeqNr(inhaberSequenceNumber));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(sequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getRemark()).isNull();
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId())).isEmpty();
    }

    @Test
    void givenEmptyRemark_whenCreatingMarkRegistration_thenNoRegistrationCommentIsCreated() {
        // Given
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final var zeichen = zeichenGenerator.generate(inh -> inh
                .seqNr(sequenceNumber)
                .bemerkung("")
                .inhSeqNr(inhaberSequenceNumber));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(sequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getRemark()).isEmpty();
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId())).isEmpty();
    }

    @Test
    void createNewPreziusEntity_whenBewilligungSeqNrIsNotNull_thenSetLicencesToNewMarkRegistration() {
        // Given
        final long inhaberSequenceNumber = 56L;
        final long licenceShabSequenceNumber = 1234L;
        final int licenceTyp = 2;
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                r -> r
                        .shabSequenceNumber(licenceShabSequenceNumber)
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .licenceType(LicenceType.ASSAYER_LICENCE)));
        final long sequenceNumber = 4786L;
        final var zeichen = zeichenGenerator.generate(inh -> inh
                .seqNr(sequenceNumber)
                .typ(3)
                .inhSeqNr(inhaberSequenceNumber)
                .bewSeqNr(licenceShabSequenceNumber)
                .bewTyp(licenceTyp));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(sequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(ASSAYERS_MARK);
        assertThat(foundMarkRegistration.getLicenceRegistration()).isNotNull();
        assertThat(foundMarkRegistration.getLicenceRegistration().getId()).isEqualTo(existingLicenceRegistration.getId());
        assertThat(licenceRegistrationJpaRepository.findById(existingLicenceRegistration.getId())).isPresent();
        assertThat(licenceRegistrationJpaRepository.count()).isEqualTo(1);
    }

    @Test
    void createNewPreziusEntity_whenMarkTypeIsIndividualsMeltersMark_thenCreateBothNewMarkAndLicenceRegistration() {
        // Given
        final long inhaberSequenceNumber = 4L;
        final long zeichenSequenceNumber = 4786L;
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(zeichenSequenceNumber)
                        .typ(2)
                        .inhSeqNr(inhaberSequenceNumber)
                        .bewTyp(null)
                        .bewSeqNr(null));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(zeichenSequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(zeichenSequenceNumber);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(INDIVIDUAL_MELTERS_MARK);
        assertThat(foundMarkRegistration.getLegacyOwner().getId()).isEqualTo(existingLegacyOwner.getId());
        assertThat(foundMarkRegistration.getLicenceRegistration()).isNotNull();
        assertThat(foundMarkRegistration.getLicenceRegistration().getId()).isNotNull();
        assertThat(foundMarkRegistration.getLicenceRegistration().getShabSequenceNumber()).isEqualTo(10001L);
        assertThat(foundMarkRegistration.getLicenceRegistration().getBusinessId()).isEqualTo("PMIL-010001");
        assertThat(foundMarkRegistration.getLicenceRegistration().getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(foundMarkRegistration.getLicenceRegistration().getLicenceType()).isEqualTo(LicenceType.INDIVIDUAL_MELTERS_LICENCE);
        assertThat(foundMarkRegistration.getLicenceRegistration().getLegacyOwner().getId()).isEqualTo(existingLegacyOwner.getId());
        assertThat(foundMarkRegistration.getLicenceRegistration().getBusinessPartner()).isNull();
        assertThat(foundMarkRegistration.getLicenceRegistration().getPdfDocumentId()).isNotNull();
        assertThat(foundMarkRegistration.getLicenceRegistration().getRemark()).isEqualTo("Automatically created from MarkRegistration with businessId PMIM-004786");
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getLicenceRegistration().getId()))
                .extracting("comment")
                .containsExactly("Automatically created from MarkRegistration with businessId PMIM-004786");
        assertThat(foundMarkRegistration.getLicenceRegistration().getAppliedOn()).isEqualTo(foundMarkRegistration.getAppliedOn());
        assertThat(foundMarkRegistration.getLicenceRegistration().getRegisteredOn()).isEqualTo(foundMarkRegistration.getRegisteredOn());
        assertThat(foundMarkRegistration.getLicenceRegistration().getValidFrom()).isEqualTo(foundMarkRegistration.getValidFrom());
        assertThat(foundMarkRegistration.getLicenceRegistration().getLastRenewalOn()).isEqualTo(foundMarkRegistration.getLastRenewalOn());
        assertThat(foundMarkRegistration.getLicenceRegistration().getExpiresOn()).isEqualTo(foundMarkRegistration.getExpiresOn());
        assertThat(foundMarkRegistration.getLicenceRegistration().getDeletedOn()).isEqualTo(foundMarkRegistration.getDeletedOn());
        assertThat(foundMarkRegistration.getLicenceRegistration().getCreatedAt()).isEqualTo(foundMarkRegistration.getCreatedAt());
        assertThat(foundMarkRegistration.getLicenceRegistration().getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
        assertThat(licenceRegistrationJpaRepository.count()).isEqualTo(1);
    }

    @Test
    void createNewPreziusEntity_whenBewilligungSeqNrIsNotNullAndMarkTypeIsIndividualMeltersMark_thenSetExistingLicenceAndDoNotCreateANewOne() {
        // Given
        final long inhaberSequenceNumber = 56L;
        final long licenceShabSequenceNumber = 1234L;
        final int licenceTyp = 2;
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                r -> r
                        .shabSequenceNumber(licenceShabSequenceNumber)
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .licenceType(LicenceType.ASSAYER_LICENCE)));
        final long sequenceNumber = 4786L;
        final var zeichen = zeichenGenerator.generate(inh -> inh
                .seqNr(sequenceNumber)
                .typ(2)
                .inhSeqNr(inhaberSequenceNumber)
                .bewSeqNr(licenceShabSequenceNumber)
                .bewTyp(licenceTyp));

        // When
        stepUnderTest.createNewPreziusEntity(zeichen);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberWithEagerlyFetchedObjects(sequenceNumber).orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(INDIVIDUAL_MELTERS_MARK);
        assertThat(foundMarkRegistration.getLicenceRegistration()).isNotNull();
        assertThat(foundMarkRegistration.getLicenceRegistration().getId()).isEqualTo(existingLicenceRegistration.getId());
        assertThat(licenceRegistrationJpaRepository.findById(existingLicenceRegistration.getId())).isPresent();
        assertThat(licenceRegistrationJpaRepository.count()).isEqualTo(1);
    }

    @Test
    void updatePreziusEntity_shouldUpdateExistingMarkRegistration() {
        final long updatedInhaberSequenceNumber = 57L;
        final var legacyOwnerBefore = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final var updatedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(updatedInhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final String characterCombination = "Updated F H O";
        final String numberCombination = "Updated 0 0 7";
        final var erhabenState = Zeichen.ErhabenState.J;
        final LocalDate appliedOn = LocalDate.of(2025, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2025, 1, 15);
        final LocalDate validFrom = LocalDate.of(2025, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2025, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2025, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2025, 3, 17);
        final String remark = "Updated Test Remark Mark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .kM(0)
                        .inhSeqNr(updatedInhaberSequenceNumber)
                        .buKombi(characterCombination)
                        .zaKombi(numberCombination)
                        .erhaben(erhabenState)
                        .eingang(appliedOn)
                        .eintrag(registeredOn)
                        .gueltAb(validFrom)
                        .erneuDat(lastRenewalOn)
                        .verfall(expiresOn)
                        .geloescht(deletedOn)
                        .bemerkung(remark)
                        .dm(modifiedAt));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .markType(INDIVIDUAL_MELTERS_MARK)
                        .legacyOwner(legacyOwnerBefore)));
        final var originalBusinessId = existingMarkRegistration.getBusinessId();

        // When
        stepUnderTest.updatePreziusEntity(zeichen, existingMarkRegistration);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(INDIVIDUAL_MELTERS_MARK);
        assertThat(foundMarkRegistration.getBusinessId()).isEqualTo(originalBusinessId);
        assertThat(foundMarkRegistration.getBusinessPartner()).isNull();
        assertThat(foundMarkRegistration.getLegacyOwner().getId()).isEqualTo(updatedLegacyOwner.getId());
        assertThat(foundMarkRegistration.getPdfDocumentId()).isNotNull();
        assertThat(foundMarkRegistration.isElevated()).isEqualTo(erhabenState.isElevated());
        assertThat(foundMarkRegistration.getNumbersCombination()).isEqualTo(numberCombination);
        assertThat(foundMarkRegistration.getCharactersCombination()).isEqualTo(characterCombination);
        assertThat(foundMarkRegistration.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(foundMarkRegistration.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(foundMarkRegistration.getValidFrom()).isEqualTo(validFrom);
        assertThat(foundMarkRegistration.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(foundMarkRegistration.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(foundMarkRegistration.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(foundMarkRegistration.getRemark()).isEqualTo(remark);
        assertThat(foundMarkRegistration.getCreatedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(existingMarkRegistration.getCreatedAt().truncatedTo(ChronoUnit.MILLIS));
        assertThat(foundMarkRegistration.getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
    }

    @Test
    void updatePreziusEntity_whenRemarkHasChangedThenCreateNewRegistrationComment() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final long sequenceNumber = 4786L;
        final String oldRemark = "Old Remark";
        final String updatedRemark = "Updated Remark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                        .bemerkung(updatedRemark)
                        .dm(modifiedAt));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .markType(INDIVIDUAL_MELTERS_MARK)
                        .remark(oldRemark)
                        .legacyOwner(legacyOwner)));

        // When
        stepUnderTest.updatePreziusEntity(zeichen, existingMarkRegistration);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(INDIVIDUAL_MELTERS_MARK);
        assertThat(foundMarkRegistration.getRemark()).isEqualTo(updatedRemark);
        final var foundComments = registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId());
        assertThat(foundComments).hasSize(1);
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId()))
                .extracting("comment")
                .containsExactly(updatedRemark);
    }

    @Test
    void updatePreziusEntity_whenRemarkHasNotChangedThenDoNotCreateRegistrationComment() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final long sequenceNumber = 4786L;
        final String remarkUnchanged = "My Remark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                        .bemerkung(remarkUnchanged)
                        .dm(modifiedAt));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .markType(INDIVIDUAL_MELTERS_MARK)
                        .remark(remarkUnchanged)
                        .legacyOwner(legacyOwner)));

        // When
        stepUnderTest.updatePreziusEntity(zeichen, existingMarkRegistration);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(foundMarkRegistration.getMarkType()).isEqualTo(INDIVIDUAL_MELTERS_MARK);
        assertThat(foundMarkRegistration.getRemark()).isEqualTo(remarkUnchanged);
        final var foundComments = registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId());
        assertThat(foundComments).isEmpty();
    }

    @Test
    void givenEmptyRemark_whenUpdatingMarkRegistration_thenNoRegistrationCommentIsCreated() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final long sequenceNumber = 4786L;
        final var zeichen = zeichenGenerator.generate(inh -> inh
                .seqNr(sequenceNumber)
                .typ(2)
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .bemerkung(""));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .markType(INDIVIDUAL_MELTERS_MARK)
                        .remark("Old Remark")
                        .legacyOwner(legacyOwner)));

        // When
        stepUnderTest.updatePreziusEntity(zeichen, existingMarkRegistration);

        // Then
        final var foundMarkRegistration = markRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkRegistration.getRemark()).isEmpty();
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId())).isEmpty();
    }

    @Test
    void whenLicenceRegistrationUpdated_thenRegistrationUpdateEventPortIsCalled() {
        final long updatedInhaberSequenceNumber = 57L;
        final var legacyOwnerBefore = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(updatedInhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final String characterCombination = "Updated F H O";
        final String numberCombination = "Updated 0 0 7";
        final var erhabenState = Zeichen.ErhabenState.J;
        final LocalDate appliedOn = LocalDate.of(2025, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2025, 1, 15);
        final LocalDate validFrom = LocalDate.of(2025, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2025, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2025, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2025, 3, 17);
        final String remark = "Updated Test Remark Mark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var zeichen = zeichenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .kM(0)
                        .inhSeqNr(updatedInhaberSequenceNumber)
                        .buKombi(characterCombination)
                        .zaKombi(numberCombination)
                        .erhaben(erhabenState)
                        .eingang(appliedOn)
                        .eintrag(registeredOn)
                        .gueltAb(validFrom)
                        .erneuDat(lastRenewalOn)
                        .verfall(expiresOn)
                        .geloescht(deletedOn)
                        .bemerkung(remark)
                        .dm(modifiedAt));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .markType(INDIVIDUAL_MELTERS_MARK)
                        .legacyOwner(legacyOwnerBefore)));

        // When
        stepUnderTest.updatePreziusEntity(zeichen, existingMarkRegistration);

        // Then
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(existingMarkRegistration);
    }

}
