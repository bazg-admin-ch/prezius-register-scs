package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mark_descriptor_to_mark_registration")
@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
public class MarkDescriptorToMarkRegistration implements HasTimestamps {

    @EmbeddedId
    private MarkDescriptorToMarkRegistrationId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("markDescriptorId")
    @JoinColumn(name = "mark_descriptor_id")
    private MarkDescriptor markDescriptor;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("markRegistrationId")
    @JoinColumn(name = "mark_registration_id")
    private MarkRegistration markRegistration;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public static MarkDescriptorToMarkRegistration createFromLegacyData(
            final MarkDescriptor markDescriptor, final MarkRegistration markRegistration,
            final LocalDate createdOn) {
        final MarkDescriptorToMarkRegistrationId id = new MarkDescriptorToMarkRegistrationId(markDescriptor.getId(), markRegistration.getId());
        return new MarkDescriptorToMarkRegistration(
                id, markDescriptor, markRegistration,
                createdOn.atStartOfDay(),
                createdOn.atStartOfDay());
    }

    public static MarkDescriptorToMarkRegistration createNew(
            final MarkDescriptor markDescriptor, final MarkRegistration markRegistration) {
        final MarkDescriptorToMarkRegistrationId id = new MarkDescriptorToMarkRegistrationId(markDescriptor.getId(), markRegistration.getId());
        final LocalDateTime now = LocalDateTime.now();
        return new MarkDescriptorToMarkRegistration(id, markDescriptor, markRegistration, now, now);
    }

    public void synchronizeWithLegacyData(final LocalDate createdOn) {
        this.createdAt = createdOn.atStartOfDay();
        this.modifiedAt = this.createdAt;
    }
}
