package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class RegistrationChangeLog implements HasTimestamps {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    protected RegistrationChangeType changeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id", nullable = false)
    @Setter(AccessLevel.PACKAGE)
    protected Registration registration;

    private Long legacyShabSequenceNumber;
    private String legacyInhaberJnCompositeKey;
    private LocalDate changedOn;
    private UUID oldLegacyOwnerId;
    private String oldBusinessPartnerId;
    private String oldBusinessPartnerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "\"trigger\"", nullable = false)
    private RegistrationChangeTrigger trigger;

    private UUID applicationId;

    public LocalDateTime getModifiedAt() {
        return changedOn.atStartOfDay();
    }

    public LocalDateTime getCreatedAt() {
        return changedOn.atStartOfDay();
    }

    public static RegistrationChangeLog createFromShabLegacyData(
            final long legacyShabSequenceNumber,
            final RegistrationChangeType changeType, final Registration registration,
            final LocalDate changedOn, final UUID oldLegacyOwnerId) {
        return new RegistrationChangeLog(
                null, changeType,
                registration, legacyShabSequenceNumber, null,
                changedOn, oldLegacyOwnerId,
                null, null,
                RegistrationChangeTrigger.LEGACY_DATA_SYNCHRONIZATION, null
        );
    }

    public static RegistrationChangeLog createFromInhaberJnLegacyData(
            final String legacyInhaberJnCompositeKey,
            final RegistrationChangeType changeType, final Registration registration,
            final LocalDate changedOn, final UUID oldLegacyOwnerId) {
        return new RegistrationChangeLog(
                null, changeType,
                registration, null,
                legacyInhaberJnCompositeKey,
                changedOn, oldLegacyOwnerId,
                null, null,
                RegistrationChangeTrigger.LEGACY_DATA_SYNCHRONIZATION, null
        );
    }

    public static RegistrationChangeLog createNew(
            final RegistrationChangeType changeType,
            final Registration registration,
            final RegistrationChangeTrigger trigger,
            final UUID applicationId) {
        return new RegistrationChangeLog(
                null, changeType,
                registration, null, null,
                LocalDate.now(), null,
                null, null,
                trigger, applicationId
        );
    }
}
