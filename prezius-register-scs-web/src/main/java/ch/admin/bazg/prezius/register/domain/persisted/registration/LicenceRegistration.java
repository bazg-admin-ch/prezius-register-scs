package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.domainservice.RegistrationBusinessIdGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.time.Month;

@Getter
@Entity
@DiscriminatorValue("LICENCE")
public class LicenceRegistration extends Registration {

    private static final int PURCHASE_REGISTRATION_SURVEILLANCE_INTERVAL_YEARS = 4;

    @Enumerated(EnumType.STRING)
    private LicenceType licenceType;

    protected LicenceRegistration() {
        super.type = RegistrationType.LICENCE;
    }

    public static LicenceRegistration createFromLegacyData(
            final LicenceType licenceType, final long shabSequenceNumber,
            final LegacyOwner legacyOwner, final OnboardedBusinessPartner businessPartner,
            final String remark, final LocalDate appliedOn,
            final LocalDate registeredOn, final LocalDate validFrom,
            final LocalDate lastRenewalOn, final LocalDate expiresOn,
            final LocalDate deletedOn,
            final LocalDate createdOn, final LocalDate modifiedOn) {
        final String businessId = RegistrationBusinessIdGenerator.generate(licenceType, shabSequenceNumber);
        final var pdfDocumentId = FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive() ? DocumentId.createNew() : DocumentId.createLastGeneratedNow();
        return new LicenceRegistration(
                businessId,
                shabSequenceNumber, businessPartner, legacyOwner, null, pdfDocumentId,
                remark, null, null, appliedOn, registeredOn,
                validFrom, lastRenewalOn, expiresOn, null,
                deletedOn, createdOn.atStartOfDay(), modifiedOn.atStartOfDay(),
                null, null,
                licenceType
        );
    }

    public static LicenceRegistration createNewFromIndividualMeltersMark(final MarkRegistration markRegistration, final long shabSequenceNumber) {
        final LicenceType licenceType = LicenceType.INDIVIDUAL_MELTERS_LICENCE;
        final String businessId = RegistrationBusinessIdGenerator.generate(licenceType, shabSequenceNumber);
        final String remark = "Automatically created from MarkRegistration with businessId %s".formatted(markRegistration.getBusinessId());
        final var pdfDocumentId = FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive() ? DocumentId.createNew() : DocumentId.createLastGeneratedNow();
        return new LicenceRegistration(
                businessId, shabSequenceNumber,
                markRegistration.getBusinessPartner(), markRegistration.getLegacyOwner(), null,
                pdfDocumentId, remark, null, null,
                markRegistration.getAppliedOn(), markRegistration.getRegisteredOn(),
                markRegistration.getValidFrom(), markRegistration.getLastRenewalOn(),
                markRegistration.getExpiresOn(), markRegistration.getNextSurveillanceDueOn(), markRegistration.getDeletedOn(),
                markRegistration.getCreatedAt(), markRegistration.getModifiedAt(),
                null, null,
                licenceType
        );
    }

    public static LicenceRegistration createNew(
            final LicenceType licenceType, final long sequenceNumber,
            final OnboardedBusinessPartner businessPartner,
            final String remark, final LocalDate appliedOn, final LocalDate registeredOn,
            final LocalDate validFrom, final LocalDate expiresOn, final LocalDate nextSurveillanceDueOn) {
        final LocalDateTime now = LocalDateTime.now();
        final var pdfDocumentId = FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive() ? DocumentId.createNew() : DocumentId.createLastGeneratedNow();
        final String businessId = RegistrationBusinessIdGenerator.generate(licenceType, sequenceNumber);
        return new LicenceRegistration(
                businessId,
                sequenceNumber, businessPartner, null, null, pdfDocumentId,
                remark, null, null, appliedOn, registeredOn,
                validFrom, null, expiresOn, nextSurveillanceDueOn,
                null, now, now,
                null, null,
                licenceType
        );
    }

    public void synchronizeWithLegacyData(final LegacyOwner legacyOwner, final OnboardedBusinessPartner businessPartner,
                                          final String remark,
                                          final LocalDate appliedOn, final LocalDate registeredOn,
                                          final LocalDate validFrom, final LocalDate lastRenewalOn,
                                          final LocalDate expiresOn, final LocalDate deletedOn,
                                          final LocalDate modifiedOn) {
        this.legacyOwner = legacyOwner;
        this.businessPartner = businessPartner;
        this.remark = remark;
        this.appliedOn = appliedOn;
        this.registeredOn = registeredOn;
        this.validFrom = validFrom;
        this.lastRenewalOn = lastRenewalOn;
        this.expiresOn = expiresOn;
        this.deletedOn = deletedOn;
        modifiedAt = modifiedOn.atStartOfDay();
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            this.pdfDocumentId = DocumentId.createLastGeneratedNow();
        }
    }

    @Builder(toBuilder = true)
    public LicenceRegistration(final String businessId, final long shabSequenceNumber, final OnboardedBusinessPartner businessPartner,
                               final LegacyOwner legacyOwner, final LicenceRegistration licenceRegistration, final DocumentId pdfDocumentId,
                               final String remark, final UUID publicationId, final String publicationNumber,
                               final LocalDate appliedOn, final LocalDate registeredOn, final LocalDate validFrom, final LocalDate lastRenewalOn,
                               final LocalDate expiresOn, final LocalDate nextSurveillanceDueOn, final LocalDate deletedOn, final LocalDateTime createdAt, final LocalDateTime modifiedAt,
                               final LocalDateTime expirationWarningSentAt, final LocalDateTime expirationNoticeSentAt,
                               final LicenceType licenceType) {
        super(RegistrationType.LICENCE, businessId, shabSequenceNumber, businessPartner, legacyOwner, licenceRegistration,
              pdfDocumentId, remark, publicationId, publicationNumber,
              appliedOn, registeredOn, validFrom, lastRenewalOn, expiresOn, nextSurveillanceDueOn, deletedOn, createdAt, modifiedAt,
              expirationWarningSentAt, expirationNoticeSentAt);
        this.licenceType = licenceType;
    }

    @Override
    public RegistrationDetailType getDetailType() {
        return licenceType;
    }

    @Override
    public void renewSurveillance() {
        this.nextSurveillanceDueOn = switch (licenceType) {
            case PURCHASE_REGISTRATION -> nextSurveillanceDueOn.plusYears(PURCHASE_REGISTRATION_SURVEILLANCE_INTERVAL_YEARS);
            case MELTERS_LICENCE, ASSAYER_LICENCE, ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING -> LocalDate.of(nextSurveillanceDueOn.getYear() + 1, Month.JANUARY, 1);
            default -> throw new UnsupportedOperationException("Surveillance renewal is not supported for licence type %s".formatted(licenceType));
        };
    }
}
