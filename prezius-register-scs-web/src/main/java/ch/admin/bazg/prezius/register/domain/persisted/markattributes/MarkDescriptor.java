package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entity to describe some characteristics and descriptors of a mark. Used to search for marks based on those descriptors
 */
@Entity
@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@Builder(toBuilder = true)
public class MarkDescriptor implements HasTimestamps {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private long legacySequenceNumber;

    @Embedded
    private TranslatedDescription translatedDescription;
    private String remark;

    @OneToMany(mappedBy = "markDescriptor", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private Set<MarkDescriptorToMarkRegistration> markDescriptorToMarkRegistrationSet = new HashSet<>();

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public static MarkDescriptor createFromLegacyData(
            final long legacySequenceNumber,
            final String descriptionDe, final String descriptionFr,
            final String descriptionIt, final String descriptionEn,
            final String remark,
            final LocalDate createdOn, final LocalDate modifiedOn) {
        return new MarkDescriptor(
                null, legacySequenceNumber,
                new TranslatedDescription(descriptionDe, descriptionFr, descriptionIt, descriptionEn),
                remark, new HashSet<>(),
                LocalDateTime.of(createdOn, LocalTime.of(0, 0, 0, 0)),
                LocalDateTime.of(modifiedOn, LocalTime.of(0, 0, 0, 0))
        );
    }

    public static MarkDescriptor createNew(
            final String descriptionDe, final String descriptionFr,
            final String descriptionIt, final String descriptionEn,
            final String remark) {
        final LocalDateTime now = LocalDateTime.now();
        return new MarkDescriptor(
                null, 0,
                new TranslatedDescription(descriptionDe, descriptionFr, descriptionIt, descriptionEn),
                remark, new HashSet<>(),
                now, now
        );
    }

    public void synchronizeWithLegacyData(
            final String descriptionDe, final String descriptionFr,
            final String descriptionIt, final String descriptionEn,
            final String remark, final LocalDate modifiedOn) {
        this.translatedDescription = new TranslatedDescription(descriptionDe, descriptionFr, descriptionIt, descriptionEn);
        this.remark = remark;
        this.modifiedAt = modifiedOn.atStartOfDay();
    }
}