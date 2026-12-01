package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.domainservice.RegistrationBusinessIdGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Entity
@DiscriminatorValue("MARK")
@SuppressWarnings("java:S107")
public class MarkRegistration extends Registration {

    @Enumerated(EnumType.STRING)
    private MarkType markType;

    private String charactersCombination;
    private String numbersCombination;
    private boolean elevated;   // Fachlich deutsch: Erhaben

    @OneToMany(mappedBy = "markRegistration", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MarkFrameToMarkRegistration> markFrameToMarkRegistrationSet = new HashSet<>();

    @OneToMany(mappedBy = "markRegistration", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MarkDescriptorToMarkRegistration> markDescriptorToMarkRegistrationSet = new HashSet<>();

    private UUID markImageSourceRegistrationId;

    protected MarkRegistration() {
        super.type = RegistrationType.MARK;
    }

    public static MarkRegistration createFromLegacyData(
            final MarkType markType, final long shabSequenceNumber,
            final LegacyOwner legacyOwner, final OnboardedBusinessPartner businessPartner,
            final String remark, final LocalDate appliedOn,
            final LocalDate registeredOn, final LocalDate validFrom,
            final LocalDate lastRenewalOn, final LocalDate expiresOn,
            final LocalDate deletedOn,
            final String charactersCombination, final String numbersCombination,
            final boolean elevated,
            final LocalDate createdOn, final LocalDate modifiedOn) {
        final String businessId = RegistrationBusinessIdGenerator.generate(markType, shabSequenceNumber);
        final var pdfDocumentId = FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive() ? DocumentId.createNew() : DocumentId.createLastGeneratedNow();
        return new MarkRegistration(
                businessId,
                shabSequenceNumber, businessPartner, legacyOwner, pdfDocumentId,
                remark, null, null, appliedOn, registeredOn,
                validFrom, lastRenewalOn, expiresOn, null, deletedOn,
                createdOn.atStartOfDay(), modifiedOn.atStartOfDay(),
                null, null,
                markType,
                charactersCombination, numbersCombination, elevated,
                new HashSet<>(), new HashSet<>(),
                null, null
        );
    }

    public static MarkRegistration createNew(
            final MarkType markType, final long sequenceNumber, final OnboardedBusinessPartner businessPartner,
            final String remark, final LocalDate appliedOn,
            final String charactersCombination, final String numbersCombination,
            final boolean elevated, final UUID markImageSourceRegistrationId, final LocalDate expiresOn) {
        final var dateTimeNow = LocalDateTime.now();
        final var dateNow = dateTimeNow.toLocalDate();
        final String businessId = RegistrationBusinessIdGenerator.generate(markType, sequenceNumber);
        final var pdfDocumentId = FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive() ? DocumentId.createNew() : DocumentId.createLastGeneratedNow();
        return new MarkRegistration(
                businessId,
                sequenceNumber, businessPartner, null,
                pdfDocumentId, remark, null, null,
                appliedOn, dateNow,
                dateNow, null,
                expiresOn, null, null,
                dateTimeNow, dateTimeNow,
                null, null,
                markType,
                charactersCombination, numbersCombination, elevated,
                new HashSet<>(), new HashSet<>(),
                null, markImageSourceRegistrationId
        );
    }

    public void synchronizeWithLegacyData(final LegacyOwner legacyOwner, final OnboardedBusinessPartner businessPartner,
                                          final String remark,
                                          final LocalDate appliedOn, final LocalDate registeredOn,
                                          final LocalDate validFrom, final LocalDate lastRenewalOn,
                                          final LocalDate expiresOn, final LocalDate deletedOn,
                                          final String charactersCombination, final String numbersCombination,
                                          final boolean elevated,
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
        this.elevated = elevated;
        modifiedAt = modifiedOn.atStartOfDay();
        this.charactersCombination = charactersCombination;
        this.numbersCombination = numbersCombination;
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            this.pdfDocumentId = DocumentId.createLastGeneratedNow();
        }
    }

    public void updateAttributes(final String charactersCombination, final String numbersCombination,
                                 final Set<MarkFrameToMarkRegistration> markFrames,
                                 final Set<MarkDescriptorToMarkRegistration> markDescriptors) {
        this.charactersCombination = normalizeBlank(charactersCombination);
        this.numbersCombination = normalizeBlank(numbersCombination);
        updateFrameLinks(markFrames);
        updateDescriptorLinks(markDescriptors);
    }

    private void updateFrameLinks(final Set<MarkFrameToMarkRegistration> requestedLinks) {
        final Set<UUID> requestedIds = requestedLinks.stream()
                .map(link -> link.getId().getMarkFrameId())
                .collect(Collectors.toSet());
        markFrameToMarkRegistrationSet.removeIf(link -> !requestedIds.contains(link.getId().getMarkFrameId()));
        final Set<UUID> currentIds = markFrameToMarkRegistrationSet.stream()
                .map(link -> link.getId().getMarkFrameId())
                .collect(Collectors.toSet());
        requestedLinks.stream()
                .filter(link -> !currentIds.contains(link.getId().getMarkFrameId()))
                .forEach(markFrameToMarkRegistrationSet::add);
    }

    private void updateDescriptorLinks(final Set<MarkDescriptorToMarkRegistration> requestedLinks) {
        final Set<UUID> requestedIds = requestedLinks.stream()
                .map(link -> link.getId().getMarkDescriptorId())
                .collect(Collectors.toSet());
        markDescriptorToMarkRegistrationSet.removeIf(link -> !requestedIds.contains(link.getId().getMarkDescriptorId()));
        final Set<UUID> currentIds = markDescriptorToMarkRegistrationSet.stream()
                .map(link -> link.getId().getMarkDescriptorId())
                .collect(Collectors.toSet());
        requestedLinks.stream()
                .filter(link -> !currentIds.contains(link.getId().getMarkDescriptorId()))
                .forEach(markDescriptorToMarkRegistrationSet::add);
    }

    private String normalizeBlank(final String value) {
        return value == null || value.isBlank() ? null : value;
    }

    @Builder(toBuilder = true)
    public MarkRegistration(final String businessId, final long shabSequenceNumber, final OnboardedBusinessPartner businessPartner,
                            final LegacyOwner legacyOwner, final DocumentId pdfDocumentId,
                            final String remark, final UUID publicationId, final String publicationNumber,
                            final LocalDate appliedOn, final LocalDate registeredOn, final LocalDate validFrom, final LocalDate lastRenewalOn,
                            final LocalDate expiresOn, final LocalDate nextSurveillanceDueOn, final LocalDate deletedOn, final LocalDateTime createdAt, final LocalDateTime modifiedAt,
                            final LocalDateTime expirationWarningSentAt, final LocalDateTime expirationNoticeSentAt,
                            final MarkType markType,
                            final String charactersCombination, final String numbersCombination, final boolean elevated,
                            final Set<MarkFrameToMarkRegistration> markFrameToMarkRegistrationSet, final Set<MarkDescriptorToMarkRegistration> markDescriptorToMarkRegistrationSet,
                            final LicenceRegistration licenceRegistration, final UUID markImageSourceRegistrationId ) {
        super(RegistrationType.MARK, businessId, shabSequenceNumber, businessPartner, legacyOwner, licenceRegistration,
              pdfDocumentId, remark, publicationId, publicationNumber,
              appliedOn, registeredOn, validFrom, lastRenewalOn, expiresOn, nextSurveillanceDueOn, deletedOn, createdAt, modifiedAt,
              expirationWarningSentAt, expirationNoticeSentAt);
        this.markType = markType;
        this.charactersCombination = charactersCombination;
        this.numbersCombination = numbersCombination;
        this.elevated = elevated;
        this.markFrameToMarkRegistrationSet = markFrameToMarkRegistrationSet != null ? markFrameToMarkRegistrationSet : new HashSet<>();
        this.markDescriptorToMarkRegistrationSet = markFrameToMarkRegistrationSet != null ? markDescriptorToMarkRegistrationSet : new HashSet<>();
        this.markImageSourceRegistrationId = markImageSourceRegistrationId;
    }

    @Override
    public RegistrationDetailType getDetailType() {
        return markType;
    }
}
