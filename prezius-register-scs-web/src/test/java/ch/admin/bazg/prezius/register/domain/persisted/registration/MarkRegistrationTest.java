package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings("java:S8694")
class MarkRegistrationTest {

    @BeforeEach
    void setUp() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @Test
    void createFromLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final MarkType markType = MarkType.ASSAYERS_MARK;
        final long shabSequenceNumber = 123L;
        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId));
        final String remark = "Test remark";
        final LocalDate appliedOn = LocalDate.of(2020, 3, 9);
        final LocalDate registeredOn = LocalDate.of(2020,4, 21);
        final LocalDate validFrom = LocalDate.of(2020,4, 22);
        final LocalDate lastRenewalOn = LocalDate.of(2025,1, 31);
        final LocalDate expiresOn = LocalDate.of(2030,12, 31);
        final LocalDate deletedOn = LocalDate.of(2025,3, 2);
        final String charactersCombination = "ABC";
        final String numbersCombination = "123";
        final boolean elevated = true;
        final LocalDate createdOn = LocalDate.of(2025, 10, 30);
        final LocalDate modifiedOn = LocalDate.of(2025, 11, 1);

        // When
        final MarkRegistration result = MarkRegistration.createFromLegacyData(
                markType, shabSequenceNumber,
                legacyOwner, businessPartner,
                remark,
                appliedOn, registeredOn,
                validFrom, lastRenewalOn,
                expiresOn, deletedOn,
                charactersCombination, numbersCombination, elevated,
                createdOn, modifiedOn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(result.getBusinessId()).isEqualTo("PMAM-000123");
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
        assertThat(result.getMarkType()).isEqualTo(markType);
        assertThat(result.getCharactersCombination()).isEqualTo(charactersCombination);
        assertThat(result.getNumbersCombination()).isEqualTo(numbersCombination);
        assertThat(result.isElevated()).isEqualTo(elevated);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), true);
        assertThat(result.getMarkFrameToMarkRegistrationSet()).isEmpty();
        assertThat(result.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(result.getModifiedAt()).isEqualTo(modifiedOn.atStartOfDay());
        assertThat(result.getLicenceRegistration()).isNull();
        assertThat(result.getMarkImageSourceRegistrationId()).isNull();
    }

    @Test
    void updateAttributes_whenNoLinksExist_thenAddsLinks() {
        final MarkRegistration registration = RegistrationGenerator.generateAsMark(
                builder -> builder.markFrameToMarkRegistrationSet(new HashSet<>())
                        .markDescriptorToMarkRegistrationSet(new HashSet<>()));
        final UUID frameId = UUID.randomUUID();
        final UUID descriptorId = UUID.randomUUID();
        final MarkFrame frame = MarkFrame.builder().id(frameId).build();
        final MarkDescriptor descriptor = MarkDescriptor.builder().id(descriptorId).build();
        final MarkFrameToMarkRegistration frameLink = MarkFrameToMarkRegistration.createNew(frame, registration);
        final MarkDescriptorToMarkRegistration descriptorLink = MarkDescriptorToMarkRegistration.createNew(descriptor, registration);

        registration.updateAttributes("ABC", "123", Set.of(frameLink), Set.of(descriptorLink));

        assertThat(registration.getCharactersCombination()).isEqualTo("ABC");
        assertThat(registration.getNumbersCombination()).isEqualTo("123");
        assertThat(registration.getMarkFrameToMarkRegistrationSet()).containsExactly(frameLink);
        assertThat(registration.getMarkDescriptorToMarkRegistrationSet()).containsExactly(descriptorLink);
    }

    @Test
    void updateAttributes_whenExistingLinksAreRequestedAgain_thenKeepsTheirCreatedAt() {
        final MarkRegistration registration = RegistrationGenerator.generateAsMark(
                builder -> builder.markFrameToMarkRegistrationSet(new HashSet<>())
                        .markDescriptorToMarkRegistrationSet(new HashSet<>()));
        final MarkFrame frame = MarkFrame.builder().id(UUID.randomUUID()).build();
        final MarkDescriptor descriptor = MarkDescriptor.builder().id(UUID.randomUUID()).build();
        final MarkFrameToMarkRegistration frameLink = MarkFrameToMarkRegistration.createNew(frame, registration);
        final MarkDescriptorToMarkRegistration descriptorLink = MarkDescriptorToMarkRegistration.createNew(descriptor, registration);

        registration.getMarkFrameToMarkRegistrationSet().add(frameLink);
        registration.getMarkDescriptorToMarkRegistrationSet().add(descriptorLink);
        final LocalDateTime frameCreatedAt = frameLink.getCreatedAt();
        final LocalDateTime descriptorCreatedAt = descriptorLink.getCreatedAt();

        registration.updateAttributes("DEF", "456", Set.of(
                MarkFrameToMarkRegistration.createNew(frame, registration)
        ), Set.of(
                MarkDescriptorToMarkRegistration.createNew(descriptor, registration)
        ));

        assertThat(registration.getCharactersCombination()).isEqualTo("DEF");
        assertThat(registration.getNumbersCombination()).isEqualTo("456");
        assertThat(registration.getMarkFrameToMarkRegistrationSet()).singleElement()
                .extracting(MarkFrameToMarkRegistration::getCreatedAt).isEqualTo(frameCreatedAt);
        assertThat(registration.getMarkDescriptorToMarkRegistrationSet()).singleElement()
                .extracting(MarkDescriptorToMarkRegistration::getCreatedAt).isEqualTo(descriptorCreatedAt);
    }

    @Test
    void updateAttributes_whenLinksExistAndEmptyValuesAreRequested_thenClearsAttributes() {
        final MarkRegistration registration = RegistrationGenerator.generateAsMark(
                builder -> builder.markFrameToMarkRegistrationSet(new HashSet<>())
                        .markDescriptorToMarkRegistrationSet(new HashSet<>()));
        final MarkFrame frame = MarkFrame.builder().id(UUID.randomUUID()).build();
        final MarkDescriptor descriptor = MarkDescriptor.builder().id(UUID.randomUUID()).build();
        registration.getMarkFrameToMarkRegistrationSet().add(MarkFrameToMarkRegistration.createNew(frame, registration));
        registration.getMarkDescriptorToMarkRegistrationSet().add(MarkDescriptorToMarkRegistration.createNew(descriptor, registration));

        registration.updateAttributes(null, null, Set.of(), Set.of());

        assertThat(registration.getCharactersCombination()).isNull();
        assertThat(registration.getNumbersCombination()).isNull();
        assertThat(registration.getMarkFrameToMarkRegistrationSet()).isEmpty();
        assertThat(registration.getMarkDescriptorToMarkRegistrationSet()).isEmpty();
    }

    @Test
    void createFromLegacyData_whenFF3318isDisabled_lastGeneratedAtIsNotNull() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final MarkType markType = MarkType.ASSAYERS_MARK;
        final long shabSequenceNumber = 123L;
        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId));

        // When
        final MarkRegistration result = MarkRegistration.createFromLegacyData(
                markType, shabSequenceNumber,
                legacyOwner, businessPartner,
                "remark",
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                "12", "34", true,
                LocalDate.now(), LocalDate.now());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.MARK);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), false);
    }

    @Test
    void createNew_whenCalled_thenAllFieldsAreSet() {
        // Given
        final MarkType markType = MarkType.RESPONSIBILITY_MARK;
        final long sequenceNumber = 100123;
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId));
        final String remark = "Test remark";
        final LocalDate appliedOn = LocalDate.of(2020,3, 9);
        final String charactersCombination = "ABC";
        final String numbersCombination = "123";
        final boolean elevated = true;
        final LocalDate now = LocalDate.now();
        final UUID markImageSourceRegistrationId = UUID.randomUUID();

        // When
        final MarkRegistration result = MarkRegistration.createNew(
                markType, sequenceNumber, businessPartner,
                remark, appliedOn, charactersCombination, numbersCombination, elevated, markImageSourceRegistrationId, LocalDate.now().plusYears(20));

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(result.getBusinessId()).isEqualTo("PMRM-100123");
        assertThat(result.getShabSequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(result.getBusinessPartner().getId()).isEqualTo(businessPartnerId);
        assertThat(result.getLegacyOwner()).isNull();
        assertThat(result.getRemark()).isEqualTo(remark);
        assertThat(result.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(result.getRegisteredOn()).isEqualTo(now);
        assertThat(result.getValidFrom()).isEqualTo(now);
        assertThat(result.getLastRenewalOn()).isNull();
        assertThat(result.getExpiresOn()).isEqualTo(now.plusYears(20));
        assertThat(result.getNextSurveillanceDueOn()).isNull();
        assertThat(result.getDeletedOn()).isNull();
        assertThat(result.getCreatedAt())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isEqualTo(result.getModifiedAt());
        assertThat(result.getMarkType()).isEqualTo(markType);
        assertThat(result.getLicenceRegistration()).isNull();
        assertThat(result.getCharactersCombination()).isEqualTo(charactersCombination);
        assertThat(result.getNumbersCombination()).isEqualTo(numbersCombination);
        assertThat(result.isElevated()).isEqualTo(elevated);
        assertThat(result.getMarkImageSourceRegistrationId()).isEqualTo(markImageSourceRegistrationId);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), true);
        assertThat(result.getMarkFrameToMarkRegistrationSet()).isEmpty();
    }

    @Test
    void createNew_whenFF3318isDisabled_lastGeneratedAtIsNotNull() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final MarkType markType = MarkType.RESPONSIBILITY_MARK;
        final long sequenceNumber = 100123;
        final String businessPartnerId = "BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId));

        // When
        final MarkRegistration result = MarkRegistration.createNew(
                markType, sequenceNumber, businessPartner,
                "remark", LocalDate.now(), "AB", "12", true, null, LocalDate.now());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getType()).isEqualTo(RegistrationType.MARK);
        this.assertPdfDocumentIdAndContentIsNotNull(result.getPdfDocumentId(), false);
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenMarkRegistrationIsUpdated() {
        // Given
        final long shabSequenceNumber = 34L;
        final LocalDateTime originalCreatedAt = LocalDateTime.now().minusYears(1);
        final var originalPdfDocumentId = DocumentIdGenerator.generate();
        final var markRegistration = RegistrationGenerator.generateAsMark(
                r -> r
                        .shabSequenceNumber(shabSequenceNumber)
                        .legacyOwner(LegacyOwnerGenerator.generate())
                        .markType(MarkType.RESPONSIBILITY_MARK)
                        .createdAt(originalCreatedAt)
                        .pdfDocumentId(originalPdfDocumentId)
                        .elevated(false));
        final var originalBusinessId = markRegistration.getBusinessId();

        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String businessPartnerId = "Updated BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId));
        final String remark = "Updated Test remark";
        final LocalDate appliedOn = LocalDate.of(2026, 3, 9);
        final LocalDate registeredOn = LocalDate.of(2026,4, 21);
        final LocalDate validFrom = LocalDate.of(2026,4, 22);
        final LocalDate lastRenewalOn = LocalDate.of(2026,1, 31);
        final LocalDate expiresOn = LocalDate.of(2026,12, 31);
        final LocalDate deletedOn = LocalDate.of(2026,3, 2);
        final String charactersCombination = "EFG";
        final String numbersCombination = "589";
        final boolean elevated = true;
        final LocalDate modifiedOn = LocalDate.of(2026, 11, 1);
        final UUID markRegistrationIdBeforeUpdate = markRegistration.getMarkImageSourceRegistrationId();

        // When

        markRegistration.synchronizeWithLegacyData(
                legacyOwner, businessPartner,
                remark,
                appliedOn, registeredOn,
                validFrom, lastRenewalOn,
                expiresOn, deletedOn,
                charactersCombination, numbersCombination, elevated,
                modifiedOn);

        // Then
        assertThat(markRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(markRegistration.getBusinessId()).isEqualTo(originalBusinessId);
        assertThat(markRegistration.getShabSequenceNumber()).isEqualTo(shabSequenceNumber);
        assertThat(markRegistration.getBusinessPartner().getId()).isEqualTo(businessPartnerId);
        assertThat(markRegistration.getLegacyOwner().getId()).isEqualTo(legacyOwner.getId());
        assertThat(markRegistration.getRemark()).isEqualTo(remark);
        assertThat(markRegistration.getAppliedOn()).isEqualTo(appliedOn);
        assertThat(markRegistration.getRegisteredOn()).isEqualTo(registeredOn);
        assertThat(markRegistration.getValidFrom()).isEqualTo(validFrom);
        assertThat(markRegistration.getLastRenewalOn()).isEqualTo(lastRenewalOn);
        assertThat(markRegistration.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(markRegistration.getDeletedOn()).isEqualTo(deletedOn);
        assertThat(markRegistration.getMarkType()).isEqualTo(MarkType.RESPONSIBILITY_MARK);
        assertThat(markRegistration.getCharactersCombination()).isEqualTo(charactersCombination);
        assertThat(markRegistration.getNumbersCombination()).isEqualTo(numbersCombination);
        assertThat(markRegistration.isElevated()).isEqualTo(elevated);
        assertThat(markRegistration.getMarkFrameToMarkRegistrationSet()).isEmpty();
        assertThat(markRegistration.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(markRegistration.getModifiedAt()).isEqualTo(modifiedOn.atStartOfDay());
        assertThat(markRegistration.getPdfDocumentId()).usingRecursiveComparison().isEqualTo(originalPdfDocumentId);
        assertThat(markRegistration.getMarkImageSourceRegistrationId()).isEqualTo(markRegistrationIdBeforeUpdate);
    }

    @Test
    void synchronizeWithLegacyData_whenFF3318isDisabled_lastGeneratedAtIsNotNull() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final long shabSequenceNumber = 34L;
        final var originalPdfDocumentId = DocumentIdGenerator.generate();
        final var markRegistration = RegistrationGenerator.generateAsMark(
                r -> r
                        .shabSequenceNumber(shabSequenceNumber)
                        .legacyOwner(LegacyOwnerGenerator.generate())
                        .markType(MarkType.RESPONSIBILITY_MARK)
                        .pdfDocumentId(originalPdfDocumentId)
                        .elevated(false));

        final LegacyOwner legacyOwner = LegacyOwnerGenerator.generate();
        final String businessPartnerId = "Updated BP456";
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId));

        // When

        markRegistration.synchronizeWithLegacyData(
                legacyOwner, businessPartner,
                "remark",
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                LocalDate.now(), LocalDate.now(),
                "AB", "12", true,
                LocalDate.now());

        // Then
        assertThat(markRegistration.getType()).isEqualTo(RegistrationType.MARK);
        assertThat(markRegistration.getPdfDocumentId()).usingRecursiveComparison().isNotEqualTo(originalPdfDocumentId);
        assertThat(markRegistration.getPdfDocumentId()).isNotNull();
        assertThat(markRegistration.getPdfDocumentId().getDe()).isNotEqualTo(originalPdfDocumentId.getDe());
        assertThat(markRegistration.getPdfDocumentId().getFr()).isNotEqualTo(originalPdfDocumentId.getFr());
        assertThat(markRegistration.getPdfDocumentId().getIt()).isNotEqualTo(originalPdfDocumentId.getIt());
        assertThat(markRegistration.getPdfDocumentId().getEn()).isNotEqualTo(originalPdfDocumentId.getEn());
        assertThat(markRegistration.getPdfDocumentId().getLastGeneratedAt()).isNotEqualTo(originalPdfDocumentId.getLastGeneratedAt());
    }

    @Test
    void assignLicenceRegistration_whenCalled_thenSetLicenceRegistration() {
        // Given
        final var markRegistration = RegistrationGenerator.generateAsMark(r -> r.licenceRegistration(null));
        final var licenceRegistration = RegistrationGenerator.generateAsLicence();

        // When
        markRegistration.assignLicenceRegistration(licenceRegistration);

        // Then
        assertThat(markRegistration.getLicenceRegistration()).isEqualTo(licenceRegistration);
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
}
