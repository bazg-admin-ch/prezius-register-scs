package ch.admin.bazg.prezius.register.domain.persisted;

import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Legacy owner entity which is synchronized from the legacy EMK Oracle Database.
 * As soon as all LegacyOwners are mapped to a BusinessPartner, we can remove this class
 */
@Entity
@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class LegacyDataSynchronizationExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private LegacyEntityTable legacyEntity;

    private LocalDate lastExecutedOn;

    public static LegacyDataSynchronizationExecution createNew(final LegacyEntityTable legacyEntity) {
        return new LegacyDataSynchronizationExecution(
                null, legacyEntity, LocalDate.of(1970, 1, 1)
        );
    }

    public void updateLastExecutedOn(final LocalDate lastExecutedOn) {
        this.lastExecutedOn = lastExecutedOn;
    }

}