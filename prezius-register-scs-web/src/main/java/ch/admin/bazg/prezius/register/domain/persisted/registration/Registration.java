package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "TYPE", discriminatorType = DiscriminatorType.STRING)
public abstract class Registration implements HasTimestamps {

    @Id
    protected final UUID id = UUID.randomUUID();

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, insertable = false, updatable = false)
    protected RegistrationType type;

    protected String businessId;
    protected long shabSequenceNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_partner_id")
    protected OnboardedBusinessPartner businessPartner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "legacy_owner_id")
    protected LegacyOwner legacyOwner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "licence_registration_id")
    protected LicenceRegistration licenceRegistration;

    @AttributeOverride(name = "en", column = @Column(name = "PDF_DOCUMENT_ID_EN"))
    @AttributeOverride(name = "de", column = @Column(name = "PDF_DOCUMENT_ID_DE"))
    @AttributeOverride(name = "fr", column = @Column(name = "PDF_DOCUMENT_ID_FR"))
    @AttributeOverride(name = "it", column = @Column(name = "PDF_DOCUMENT_ID_IT"))
    @Embedded
    protected DocumentId pdfDocumentId;

    protected String remark;

    protected UUID publicationId;
    protected String publicationNumber;

    protected LocalDate appliedOn;
    protected LocalDate registeredOn;
    protected LocalDate validFrom;
    protected LocalDate lastRenewalOn;
    protected LocalDate expiresOn;
    protected LocalDate nextSurveillanceDueOn;
    protected LocalDate deletedOn;

    protected LocalDateTime createdAt;
    @UpdateTimestamp
    protected LocalDateTime modifiedAt;

    protected LocalDateTime expirationWarningSentAt;
    protected LocalDateTime expirationNoticeSentAt;

    public boolean isActive() {
        return deletedOn == null && !isExpired();
    }

    public RegistrationStatus getStatus() {
        return isActive() ? RegistrationStatus.ACTIVE : RegistrationStatus.INACTIVE;
    }

    public boolean isExpired() {
        return expiresOn != null && !expiresOn.isAfter(LocalDate.now());
    }

    public void markExpirationWarningSent(final LocalDateTime now) {
        this.expirationWarningSentAt = now;
    }

    public void markExpirationNoticeSent(final LocalDateTime now) {
        this.expirationNoticeSentAt = now;
    }

    public void deactivate() {
        this.deletedOn = LocalDate.now();
    }

    public void renewSurveillance() {
        throw new UnsupportedOperationException("Surveillance renewal is not supported for %s".formatted(getClass().getSimpleName()));
    }

    public void delete() {
        this.deletedOn = LocalDate.now();
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            this.pdfDocumentId = DocumentId.createLastGeneratedNow();
        }
    }

    public void renew(final LocalDate newExpiresOn) {
        this.deletedOn = null;
        this.expiresOn = newExpiresOn;
        this.lastRenewalOn = LocalDate.now();
        this.expirationWarningSentAt = null;
        this.expirationNoticeSentAt = null;
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            this.pdfDocumentId = DocumentId.createLastGeneratedNow();
        }
    }

    public void updateBusinessPartner(final OnboardedBusinessPartner businessPartner) {
        this.businessPartner = businessPartner;
    }

    public void assignLicenceRegistration(final LicenceRegistration licenceRegistration) {
        this.licenceRegistration = licenceRegistration;
    }

    public abstract RegistrationDetailType getDetailType();

    public void regeneratePdfDocumentId() {
        this.pdfDocumentId = DocumentId.createLastGeneratedNow();
    }

    public boolean isPdfDocumentOutdated() {
        return pdfDocumentId.isExpired()
                || modifiedAt == null
                || modifiedAt.minusSeconds(5).isAfter(pdfDocumentId.getLastGeneratedAt());
        /*
         * Since modifiedAt is automatically set with @UpdateTimestamp when pdfDocumentId.lastGeneratedAt is updated, it's timestamp will be a few ms after lastGeneratedAt
         * Wwe added a 5s buffer to identify when modifiedAt is actually after lastGeneratedAt and not just a few ms after it.
         */
    }

}
