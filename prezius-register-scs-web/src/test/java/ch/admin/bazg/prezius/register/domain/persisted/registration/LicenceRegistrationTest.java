package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SuppressWarnings("java:S8694")
class LicenceRegistrationTest {

    @BeforeEach
    void setUp() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @Test
    void createFromLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final LicenceType licenceType = LicenceType.MELTERS_LICENCE;
        final long shabSequenceNumber = 123L;
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(businessPartnerId));
        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String remark = "Test remark";
        final LocalDate appliedOn = LocalDate.of(2020,3, 9);
        final LocalDate registeredOn = LocalDate.of(2020,4, 21);
        final LocalDate validFrom = LocalDate.of(2020,4, 22);
        final LocalDate lastRenewalOn = LocalDate.of(2025,1, 31);
        final LocalDate expiresOn = LocalDate.of(2030,12, 31);
        final LocalDate deletedOn = LocalDate.of(2025,3, 2);
        final LocalDate createdOn = LocalDate.of(2025, 6, 30);
        final LocalDate modifiedOn = LocalDate.of(2025, 7, 1);

        // When
        final LicenceRegistration result = LicenceRegistration.createFromLegacyData(
                licenceType, shabSequenceNumber,
                legacyOwner, businessPartner,
                remark, appliedOn,
                registeredOn, validFrom,
                lastRenewalOn, expiresOn,
                deletedOn,
                createdOn, modifiedOn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(result.getBusinessId()).isEqualTo("PMML-000123");
        assertThat(result.getShabSequenceNumber()).isEqualTo(shabSequenceNumber);
        assertThat(result.getBusinessPartner().getId()).isEqualTo(businessPartnerId);
        assertThat(result.getLegacyOwner().getId()).isEqualTo(legacyOwner.getId());
        assertThat(result.getRemark()).isEqualTo(remark);
        assertThat(result.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(result.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(result.getValidFrom()).isEqualTo(validFrom);
        assertThat(result.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(result.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(result.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(result.getLicenceType()).isEqualTo(licenceType);
        assertThat(result.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(result.getModifiedAt()).isEqualTo(modifiedOn.atStartOfDay());
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), true);
    }

    @Test
    void createFromLegacyData_whenFF3318isDisabled_lastGeneratedAtIsNotNull() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final LicenceType licenceType = LicenceType.MELTERS_LICENCE;
        final long shabSequenceNumber = 123L;
        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();

        // When
        final LicenceRegistration result = LicenceRegistration.createFromLegacyData(
                licenceType, shabSequenceNumber,
                legacyOwner, null,
                "remark", LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(),
                LocalDate.now(), LocalDate.now());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.LICENCE);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), false);
    }

    @Test
    void createNew_whenCalled_thenAllFieldsAreSet() {
        // Given
        final LicenceType licenceType = LicenceType.MELTERS_LICENCE;
        final String businessId = "PMML-100123";
        final long sequenceNumber = 100123;
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(businessPartnerId));
        final String remark = "Test remark";
        final LocalDate appliedOn = LocalDate.of(2020,3, 9);
        final LocalDate registeredOn = LocalDate.of(2020,3, 18);
        final LocalDate validFrom = LocalDate.of(2020,4, 22);
        final LocalDate expiresOn = LocalDate.of(2030,12, 31);
        final LocalDate nextSurveillanceDueOn = LocalDate.of(2024,4, 22);

        // When
        final LicenceRegistration result = LicenceRegistration.createNew(
                licenceType, sequenceNumber,
                businessPartner,
                remark, appliedOn, registeredOn,
                validFrom, expiresOn, nextSurveillanceDueOn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(result.getBusinessId()).isEqualTo(businessId);
        assertThat(result.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(result.getBusinessPartner().getId()).isEqualTo(businessPartnerId);
        assertThat(result.getLegacyOwner()).isNull();
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), true);
        assertThat(result.getRemark()).isEqualTo(remark);
        assertThat(result.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(result.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(result.getValidFrom()).isEqualTo(validFrom);
        assertThat(result.getLastRenewalOn()).isNull();
        assertThat(result.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(result.getNextSurveillanceDueOn()).isEqualTo(nextSurveillanceDueOn);
        assertThat(result.getDeletedOn()).isNull();
        assertThat(result.getCreatedAt())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isEqualTo(result.getModifiedAt());
        assertThat(result.getLicenceType()).isEqualTo(licenceType);
    }

    @Test
    void createNew_whenFF3318isDisabled_lastGeneratedAtIsNotNull() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final LicenceType licenceType = LicenceType.MELTERS_LICENCE;
        final long sequenceNumber = 100123;
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(businessPartnerId));

        // When
        final LicenceRegistration result = LicenceRegistration.createNew(
                licenceType, sequenceNumber,
                businessPartner,
                "remark", LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(), LocalDate.now());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.LICENCE);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), false);
    }

    @Test
    void createNewFromIndividualMeltersMark_whenCalled_thenAllFieldsAreSet() {
        // Given
        final var markRegistration = RegistrationGenerator.generateAsMark(
                r -> r
                        .markType(MarkType.INDIVIDUAL_MELTERS_MARK)
                        .legacyOwner(LegacyOwnerGenerator.generate())
                        .lastRenewalOn(LocalDate.now().minusDays(24))
                        .deletedOn(LocalDate.now().minusDays(1))
                        .shabSequenceNumber(4567L)
                        .modifiedAt(LocalDateTime.now()));
        final var licenceShabSequenceNumber = 836L;

        // When
        final LicenceRegistration result = LicenceRegistration.createNewFromIndividualMeltersMark(markRegistration, licenceShabSequenceNumber);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(result.getBusinessId()).isEqualTo("PMIL-000836");
        assertThat(result.getShabSequenceNumber()).isEqualTo(licenceShabSequenceNumber);
        assertThat(result.getBusinessPartner().getId()).isEqualTo(markRegistration.getBusinessPartner().getId());
        assertThat(result.getLegacyOwner().getId()).isEqualTo(markRegistration.getLegacyOwner().getId());
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), true);
        assertThat(result.getRemark()).isEqualTo("Automatically created from MarkRegistration with businessId PMIM-004567");
        assertThat(result.getAppliedOn()).isEqualTo(markRegistration.getAppliedOn());
        assertThat(result.getRegisteredOn()).isEqualTo(markRegistration.getRegisteredOn());
        assertThat(result.getValidFrom()).isEqualTo(markRegistration.getValidFrom());
        assertThat(result.getLastRenewalOn()).isEqualTo(markRegistration.getLastRenewalOn());
        assertThat(result.getExpiresOn()).isEqualTo(markRegistration.getExpiresOn());
        assertThat(result.getDeletedOn()).isEqualTo(markRegistration.getDeletedOn());
        assertThat(result.getCreatedAt()).isEqualTo(markRegistration.getCreatedAt());
        assertThat(result.getModifiedAt()).isEqualTo(markRegistration.getModifiedAt());
        assertThat(result.getLicenceType()).isEqualTo(LicenceType.INDIVIDUAL_MELTERS_LICENCE);
    }

    @Test
    void createNewFromIndividualMeltersMark_whenFF3318isDisabled_lastGeneratedAtIsNotNull() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final var markRegistration = RegistrationGenerator.generateAsMark(
                r -> r
                        .markType(MarkType.INDIVIDUAL_MELTERS_MARK)
                        .legacyOwner(LegacyOwnerGenerator.generate())
                        .lastRenewalOn(LocalDate.now().minusDays(24))
                        .deletedOn(LocalDate.now().minusDays(1))
                        .shabSequenceNumber(4567L)
                        .modifiedAt(LocalDateTime.now()));
        final var licenceShabSequenceNumber = 836L;

        // When
        final LicenceRegistration result = LicenceRegistration.createNewFromIndividualMeltersMark(markRegistration, licenceShabSequenceNumber);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.LICENCE);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), false);
        assertThat(result.getLicenceType()).isEqualTo(LicenceType.INDIVIDUAL_MELTERS_LICENCE);
    }

    @Test
    void assignLicenceRegistration_whenCalled_thenSetLicenceRegistration() {
        // Given
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(l -> l.licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING));
        final var requiredLicenceRegistration = RegistrationGenerator.generateAsLicence(l -> l.licenceType(LicenceType.ASSAYER_LICENCE));

        // When
        licenceRegistration.assignLicenceRegistration(requiredLicenceRegistration);

        // Then
        assertThat(licenceRegistration.getLicenceRegistration()).isEqualTo(requiredLicenceRegistration);
    }

    private void assertPdfDocumentIdAndContentIsNotNull(final DocumentId documentId, final boolean isLastGeneratedAtNull) {
        assertThat(documentId).isNotNull();
        assertThat(documentId.getDe()).isNotNull();
        assertThat(documentId.getFr()).isNotNull();
        assertThat(documentId.getIt()).isNotNull();
        assertThat(documentId.getEn()).isNotNull();
        if (isLastGeneratedAtNull) {
            assertThat(documentId.getLastGeneratedAt()).isNull();
        } else {
            assertThat(documentId.getLastGeneratedAt()).isNotNull();
        }
    }

    @Test
    void renewSurveillance_whenLicenceTypePurchaseRegistration_thenAdvancesNextSurveillanceDueOnByFourYears() {
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .nextSurveillanceDueOn(LocalDate.of(2026, 7, 13)));

        licenceRegistration.renewSurveillance();

        assertThat(licenceRegistration.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(2030, 7, 13));
    }

    @Test
    void renewSurveillance_whenLicenceTypeMeltersLicence_thenAdvancesNextSurveillanceDueOnToNextFirstOfJanuary() {
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.MELTERS_LICENCE)
                .nextSurveillanceDueOn(LocalDate.of(2027, 1, 1)));

        licenceRegistration.renewSurveillance();

        assertThat(licenceRegistration.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(2028, 1, 1));
    }

    @Test
    void renewSurveillance_whenLicenceTypeAssayerLicence_thenAdvancesNextSurveillanceDueOnToNextFirstOfJanuary() {
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.ASSAYER_LICENCE)
                .nextSurveillanceDueOn(LocalDate.of(2026, 6, 15)));

        licenceRegistration.renewSurveillance();

        assertThat(licenceRegistration.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(2027, 1, 1));
    }

    @Test
    void renewSurveillance_whenLicenceTypeAdditionalLicenceForTradingInBanking_thenAdvancesNextSurveillanceDueOnToNextFirstOfJanuary() {
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                .nextSurveillanceDueOn(LocalDate.of(2026, 1, 1)));

        licenceRegistration.renewSurveillance();

        assertThat(licenceRegistration.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(2027, 1, 1));
    }

    @Test
    void renewSurveillance_whenLicenceTypeNotSupported_thenThrowsUnsupportedOperationException() {
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)
                .nextSurveillanceDueOn(LocalDate.of(2026, 6, 15)));

        assertThatThrownBy(licenceRegistration::renewSurveillance)
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenLicenceRegistrationIsUpdated() {
        // Given
        final long shabSequenceNumber = 34L;
        final LocalDateTime originalCreatedAt = LocalDateTime.now().minusYears(1);
        final var originalPdfDocumentId = DocumentIdGenerator.generate();
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(
                r -> r
                        .shabSequenceNumber(shabSequenceNumber)
                        .legacyOwner(LegacyOwnerGenerator.generate())
                        .licenceType(LicenceType.ASSAYER_LICENCE)
                        .createdAt(originalCreatedAt)
                        .pdfDocumentId(originalPdfDocumentId));
        final var originalBusinessId = licenceRegistration.getBusinessId();

        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String businessPartnerId = "Updated BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(businessPartnerId));
        final String remark = "Updated Test remark";
        final LocalDate appliedOn = LocalDate.of(2026, 3, 9);
        final LocalDate registeredOn = LocalDate.of(2026,4, 21);
        final LocalDate validFrom = LocalDate.of(2026,4, 22);
        final LocalDate lastRenewalOn = LocalDate.of(2026,1, 31);
        final LocalDate expiresOn = LocalDate.of(2026,12, 31);
        final LocalDate deletedOn = LocalDate.of(2026,3, 2);
        final LocalDate modifiedOn = LocalDate.of(2026, 11, 1);

        // When

        licenceRegistration.synchronizeWithLegacyData(
                legacyOwner, businessPartner,
                remark,
                appliedOn, registeredOn,
                validFrom, lastRenewalOn,
                expiresOn, deletedOn,
                modifiedOn);

        // Then
        assertThat(licenceRegistration.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(licenceRegistration.getBusinessId()).isEqualTo(originalBusinessId);
        assertThat(licenceRegistration.getShabSequenceNumber()).isEqualTo(shabSequenceNumber);
        assertThat(licenceRegistration.getBusinessPartner().getId()).isEqualTo(businessPartnerId);
        assertThat(licenceRegistration.getLegacyOwner().getId()).isEqualTo(legacyOwner.getId());
        assertThat(licenceRegistration.getRemark()).isEqualTo(remark);
        assertThat(licenceRegistration.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(licenceRegistration.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(licenceRegistration.getValidFrom()).isEqualTo(validFrom);
        assertThat(licenceRegistration.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(licenceRegistration.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(licenceRegistration.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(licenceRegistration.getLicenceType()).isEqualTo(LicenceType.ASSAYER_LICENCE);
        assertThat(licenceRegistration.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(licenceRegistration.getModifiedAt()).isEqualTo(modifiedOn.atStartOfDay());
        assertThat(licenceRegistration.getPdfDocumentId()).usingRecursiveComparison().isEqualTo(originalPdfDocumentId);
        assertThat(licenceRegistration.getPdfDocumentId()).isNotNull();
    }

    @Test
    void synchronizeWithLegacyData_whenFF3318isDisabled_pdfDocumentIsNewlyGenerated() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final long shabSequenceNumber = 34L;
        final LocalDateTime originalCreatedAt = LocalDateTime.now().minusYears(1);
        final var originalPdfDocumentId = DocumentIdGenerator.generate();
        final var licenceRegistration = RegistrationGenerator.generateAsLicence(
                r -> r
                        .shabSequenceNumber(shabSequenceNumber)
                        .legacyOwner(LegacyOwnerGenerator.generate())
                        .licenceType(LicenceType.ASSAYER_LICENCE)
                        .createdAt(originalCreatedAt)
                        .pdfDocumentId(originalPdfDocumentId));
        final var originalBusinessId = licenceRegistration.getBusinessId();

        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String businessPartnerId = "Updated BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(bp -> bp.id(businessPartnerId));

        // When

        licenceRegistration.synchronizeWithLegacyData(
                legacyOwner, businessPartner,
                "remark",
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                LocalDate.now());

        // Then
        assertThat(licenceRegistration.getType()).isEqualTo(RegistrationType.LICENCE);
        assertThat(licenceRegistration.getBusinessId()).isEqualTo(originalBusinessId);
        assertThat(licenceRegistration.getLicenceType()).isEqualTo(LicenceType.ASSAYER_LICENCE);
        assertThat(licenceRegistration.getPdfDocumentId()).isNotEqualTo(originalPdfDocumentId);
        assertThat(licenceRegistration.getPdfDocumentId()).isNotNull();
        assertThat(licenceRegistration.getPdfDocumentId().getDe()).isNotEqualTo(originalPdfDocumentId.getDe());
        assertThat(licenceRegistration.getPdfDocumentId().getFr()).isNotEqualTo(originalPdfDocumentId.getFr());
        assertThat(licenceRegistration.getPdfDocumentId().getIt()).isNotEqualTo(originalPdfDocumentId.getIt());
        assertThat(licenceRegistration.getPdfDocumentId().getEn()).isNotEqualTo(originalPdfDocumentId.getEn());
        assertThat(licenceRegistration.getPdfDocumentId().getLastGeneratedAt()).isNotEqualTo(originalPdfDocumentId.getLastGeneratedAt());
    }
}
