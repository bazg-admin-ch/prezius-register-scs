package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.licenceregistration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetBewilligungPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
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

import static ch.admin.bazg.prezius.common.domain.register.LicenceType.ASSAYER_LICENCE;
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
class SynchronizeLicenceRegistrationStepIT extends ITBase {

    @MockitoBean
    private GetBewilligungPort getBewilligungPort;

    @Autowired
    private SynchronizeLicenceRegistrationStep stepUnderTest;

    @MockitoSpyBean
    SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;

    @MockitoSpyBean
    SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;

    @Test
    void fetchLegacyEntities_shouldReturnBewilligungList() {
        // Given
        final List<Bewilligung> existingBewilligungen = List.of(bewilligungGenerator.generate(), bewilligungGenerator.generate());
        when(getBewilligungPort.findAllById(anyList())).thenReturn(existingBewilligungen);

        // When
        final List<Bewilligung> result = stepUnderTest.fetchLegacyEntities(List.of(new BewilligungCompositeKey(1L, 1), new BewilligungCompositeKey(2L, 2)));

        // Then
        assertThat(result).isEqualTo(existingBewilligungen);
        verify(getBewilligungPort).findAllById(List.of(new BewilligungCompositeKey(1L, 1), new BewilligungCompositeKey(2L, 2)));
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedLicenceRegistrations() {
        // Given
        final var bewilligungId1 = new BewilligungCompositeKey(6L, 2);
        final var bewilligungId2 = new BewilligungCompositeKey(6L, 3);
        final var bewilligungId3 = new BewilligungCompositeKey(945L, 2);
        final var bewilligungIdNoLicenceRegistration = new BewilligungCompositeKey(6L, 4);
        final var licenceRegistration1 = storageHelper.store(RegistrationGenerator.generateAsLicence(lo -> lo
                .shabSequenceNumber(bewilligungId1.seqNr())
                .licenceType(ASSAYER_LICENCE)));
        final var licenceRegistration2 = storageHelper.store(RegistrationGenerator.generateAsLicence(
                lo -> lo
                        .shabSequenceNumber(bewilligungId2.seqNr())
                        .licenceType(LicenceType.MELTERS_LICENCE)));
        final var licenceRegistration3 = storageHelper.store(RegistrationGenerator.generateAsLicence(
                lo -> lo
                        .shabSequenceNumber(bewilligungId3.seqNr())
                        .licenceType(ASSAYER_LICENCE)));

        // When
        final Map<BewilligungCompositeKey, LicenceRegistration> result = stepUnderTest.fetchPreziusEntitiesMap(
                List.of(bewilligungId1, bewilligungId2, bewilligungId3, bewilligungIdNoLicenceRegistration));

        // Then
        assertThat(result).hasSize(3);
        assertThat(result.get(bewilligungId1).getId()).isEqualTo(licenceRegistration1.getId());
        assertThat(result.get(bewilligungId2).getId()).isEqualTo(licenceRegistration2.getId());
        assertThat(result.get(bewilligungId3).getId()).isEqualTo(licenceRegistration3.getId());
        assertThat(result.get(bewilligungIdNoLicenceRegistration)).isNull();
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewLicenceRegistration() {
        // Given
        final long inhaberSequenceNumber = 56L;
        final var storedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 386L;
        final LocalDate appliedOn = LocalDate.of(2024, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2024, 1, 15);
        final LocalDate validFrom = LocalDate.of(2024, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2024, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2024, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2024, 3, 17);
        final String remark = "Test Remark Licence";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(3)
                        .inhSeqNr(inhaberSequenceNumber)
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
        stepUnderTest.createNewPreziusEntity(bewilligung);

        // Then
        final var foundLicenceRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumber(sequenceNumber).orElseThrow();
        assertThat(foundLicenceRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundLicenceRegistration.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(foundLicenceRegistration.getLicenceType()).isEqualTo(LicenceType.MELTERS_LICENCE);
        assertThat(foundLicenceRegistration.getBusinessId()).isEqualTo("PMML-000386");
        assertThat(foundLicenceRegistration.getBusinessPartner()).isNull();
        assertThat(foundLicenceRegistration.getLegacyOwner().getId()).isEqualTo(storedLegacyOwner.getId());
        assertThat(foundLicenceRegistration.getPdfDocumentId()).isNotNull();
        assertThat(foundLicenceRegistration.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(foundLicenceRegistration.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(foundLicenceRegistration.getValidFrom()).isEqualTo(validFrom);
        assertThat(foundLicenceRegistration.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(foundLicenceRegistration.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(foundLicenceRegistration.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(foundLicenceRegistration.getRemark()).isEqualTo(remark);
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundLicenceRegistration.getId()))
                .extracting("comment")
                .containsExactly(remark);
        assertThat(foundLicenceRegistration.getCreatedAt()).isEqualTo(LocalDateTime.of(createdAt, LocalTime.of(0, 0, 0)));
        assertThat(foundLicenceRegistration.getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
    }

    @Test
    void createNewPreziusEntity_whenBemerkungIsNull_thenDoNotCreateRegistrationComment() {
        // Given
        final long sequenceNumber = 386L;
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(3)
                        .inhSeqNr(inhaberSequenceNumber)
                        .bemerkung(null));

        // When
        stepUnderTest.createNewPreziusEntity(bewilligung);

        // Then
        final var foundLicenceRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumber(sequenceNumber).orElseThrow();
        assertThat(foundLicenceRegistration.getRemark()).isNull();
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundLicenceRegistration.getId())).isEmpty();
    }

    @Test
    void givenEmptyRemark_whenCreatingLicenceRegistration_thenNoRegistrationCommentIsCreated() {
        // Given
        final long sequenceNumber = 386L;
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(3)
                        .inhSeqNr(inhaberSequenceNumber)
                        .bemerkung(""));

        // When
        stepUnderTest.createNewPreziusEntity(bewilligung);

        // Then
        final var foundLicenceRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumber(sequenceNumber).orElseThrow();
        assertThat(foundLicenceRegistration.getRemark()).isEmpty();
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundLicenceRegistration.getId())).isEmpty();
    }

    @Test
    void whenLicenceRegistrationCreated_thenRegistrationCreatedEventPortIsCalled() {
        // Given
        final long inhaberSequenceNumber = 56L;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhaberSequenceNumber)));
        final long sequenceNumber = 386L;
        final LocalDate appliedOn = LocalDate.of(2024, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2024, 1, 15);
        final LocalDate validFrom = LocalDate.of(2024, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2024, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2024, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2024, 3, 17);
        final String remark = "Test Remark Licence";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(3)
                        .inhSeqNr(inhaberSequenceNumber)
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
        stepUnderTest.createNewPreziusEntity(bewilligung);

        // Then
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(any(), isNull(), eq(false));
    }

    @Test
    void createNewPreziusEntity_whenLegacyOwnerCouldNotBeFound_thenThrowException() {
        // Given
        final var bewilligung = bewilligungGenerator.generate(inh -> inh.seqNr(4786L));

        // When / Then
        assertThrows(SynchronizationInconsistencyException.class, () -> stepUnderTest.createNewPreziusEntity(bewilligung));
    }

    @Test
    void createNewPreziusEntity_whenLegacyOwnerHasMatchedBusinessPartner_thenCreateLicenceRegistrationWithBusinessPartnerId() {
        // Given
        final long inhaberSequenceNumber = 56L;
        final long bewilligungSequenceNumber = 4786L;
        final String onboardedBusinessPartnerId = "5435787636";
        final var storedBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(onboardedBusinessPartnerId)));
        final var storedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo
                .legacySequenceNumber(inhaberSequenceNumber)
                .matchedBusinessPartner(storedBusinessPartner)));
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(bewilligungSequenceNumber)
                        .typ(2)
                        .inhSeqNr(inhaberSequenceNumber));

        // When
        stepUnderTest.createNewPreziusEntity(bewilligung);

        // Then
        final var foundLicenceRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumber(bewilligungSequenceNumber).orElseThrow();
        assertThat(foundLicenceRegistration.getShabSequenceNumber()).isEqualTo(bewilligungSequenceNumber);
        assertThat(foundLicenceRegistration.getBusinessId()).isEqualTo("PMAL-004786");
        assertThat(foundLicenceRegistration.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(foundLicenceRegistration.getLicenceType()).isEqualTo(ASSAYER_LICENCE);
        assertThat(foundLicenceRegistration.getBusinessPartner().getId()).isEqualTo(onboardedBusinessPartnerId);
        assertThat(foundLicenceRegistration.getLegacyOwner().getId()).isEqualTo(storedLegacyOwner.getId());
    }

    @Test
    void updatePreziusEntity_shouldUpdateExistingLicenceRegistration() {
        final long updatedInhaberSequenceNumber = 57L;
        final var legacyOwnerBefore = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final var updatedLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(updatedInhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final LocalDate appliedOn = LocalDate.of(2025, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2025, 1, 15);
        final LocalDate validFrom = LocalDate.of(2025, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2025, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2025, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2025, 3, 17);
        final String remark = "Updated Test Remark Mark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(updatedInhaberSequenceNumber)
                        .eingang(appliedOn)
                        .eintrag(registeredOn)
                        .gueltAb(validFrom)
                        .erneuDat(lastRenewalOn)
                        .verfall(expiresOn)
                        .geloescht(deletedOn)
                        .bemerkung(remark)
                        .dm(modifiedAt));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .licenceType(ASSAYER_LICENCE)
                        .legacyOwner(legacyOwnerBefore)));
        final var originalBusinessId = existingLicenceRegistration.getBusinessId();

        // When
        stepUnderTest.updatePreziusEntity(bewilligung, existingLicenceRegistration);

        // Then
        final var foundLicenceRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundLicenceRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundLicenceRegistration.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(foundLicenceRegistration.getLicenceType()).isEqualTo(ASSAYER_LICENCE);
        assertThat(foundLicenceRegistration.getBusinessId()).isEqualTo(originalBusinessId);
        assertThat(foundLicenceRegistration.getBusinessPartner()).isNull();
        assertThat(foundLicenceRegistration.getLegacyOwner().getId()).isEqualTo(updatedLegacyOwner.getId());
        assertThat(foundLicenceRegistration.getPdfDocumentId()).isNotNull();
        assertThat(foundLicenceRegistration.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(foundLicenceRegistration.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(foundLicenceRegistration.getValidFrom()).isEqualTo(validFrom);
        assertThat(foundLicenceRegistration.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(foundLicenceRegistration.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(foundLicenceRegistration.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(foundLicenceRegistration.getRemark()).isEqualTo(remark);
        assertThat(foundLicenceRegistration.getCreatedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(existingLicenceRegistration.getCreatedAt().truncatedTo(ChronoUnit.MILLIS));
        assertThat(foundLicenceRegistration.getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
    }

    @Test
    void updatePreziusEntity_whenRemarkHasChangedThenCreateNewRegistrationComment() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final long sequenceNumber = 4786L;
        final String oldRemark = "Old Remark";
        final String updatedRemark = "Updated Remark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                        .bemerkung(updatedRemark)
                        .dm(modifiedAt));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .licenceType(ASSAYER_LICENCE)
                        .remark(oldRemark)
                        .legacyOwner(legacyOwner)));

        // When
        stepUnderTest.updatePreziusEntity(bewilligung, existingLicenceRegistration);

        // Then
        final var foundMarkRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getLicenceType()).isEqualTo(ASSAYER_LICENCE);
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
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                        .bemerkung(remarkUnchanged)
                        .dm(modifiedAt));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .licenceType(ASSAYER_LICENCE)
                        .remark(remarkUnchanged)
                        .legacyOwner(legacyOwner)));

        // When
        stepUnderTest.updatePreziusEntity(bewilligung, existingLicenceRegistration);

        // Then
        final var foundMarkRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkRegistration.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkRegistration.getLicenceType()).isEqualTo(ASSAYER_LICENCE);
        assertThat(foundMarkRegistration.getRemark()).isEqualTo(remarkUnchanged);
        final var foundComments = registrationCommentJpaRepository.findByRegistrationId(foundMarkRegistration.getId());
        assertThat(foundComments).isEmpty();
    }

    @Test
    void givenEmptyRemark_whenUpdatingLicenceRegistration_thenNoRegistrationCommentIsCreated() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        final long sequenceNumber = 4786L;
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                        .bemerkung(""));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .licenceType(ASSAYER_LICENCE)
                        .remark("Old Remark")
                        .legacyOwner(legacyOwner)));

        // When
        stepUnderTest.updatePreziusEntity(bewilligung, existingLicenceRegistration);

        // Then
        final var foundLicenceRegistration = licenceRegistrationJpaRepository.getByShabSequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundLicenceRegistration.getRemark()).isEmpty();
        assertThat(registrationCommentJpaRepository.findByRegistrationId(foundLicenceRegistration.getId())).isEmpty();
    }

    @Test
    void whenLicenceRegistrationUpdated_thenRegistrationUpdateEventPortIsCalled() {
        final long updatedInhaberSequenceNumber = 57L;
        final var legacyOwnerBefore = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(56L)));
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(updatedInhaberSequenceNumber)));
        final long sequenceNumber = 4786L;
        final LocalDate appliedOn = LocalDate.of(2025, 1, 1);
        final LocalDate registeredOn = LocalDate.of(2025, 1, 15);
        final LocalDate validFrom = LocalDate.of(2025, 2, 2);
        final LocalDate lastRenewalOn = LocalDate.of(2025, 2, 16);
        final LocalDate expiresOn = LocalDate.of(2025, 3, 3);
        final LocalDate deletedOn = LocalDate.of(2025, 3, 17);
        final String remark = "Updated Test Remark Mark";
        final LocalDate modifiedAt = LocalDate.of(2025, 4, 30);
        final var bewilligung = bewilligungGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .typ(2)
                        .inhSeqNr(updatedInhaberSequenceNumber)
                        .eingang(appliedOn)
                        .eintrag(registeredOn)
                        .gueltAb(validFrom)
                        .erneuDat(lastRenewalOn)
                        .verfall(expiresOn)
                        .geloescht(deletedOn)
                        .bemerkung(remark)
                        .dm(modifiedAt));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .shabSequenceNumber(sequenceNumber)
                        .licenceType(ASSAYER_LICENCE)
                        .legacyOwner(legacyOwnerBefore)));

        // When
        stepUnderTest.updatePreziusEntity(bewilligung, existingLicenceRegistration);

        // Then
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(existingLicenceRegistration);
    }

}
