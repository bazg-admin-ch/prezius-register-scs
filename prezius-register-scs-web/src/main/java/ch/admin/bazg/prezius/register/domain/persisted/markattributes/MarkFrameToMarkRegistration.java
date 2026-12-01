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
@Table(name = "mark_frame_to_mark_registration")
@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
public class MarkFrameToMarkRegistration implements HasTimestamps {

    @EmbeddedId
    private MarkFrameToMarkRegistrationId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("markFrameId")
    @JoinColumn(name = "mark_frame_id")
    private MarkFrame markFrame;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("markRegistrationId")
    @JoinColumn(name = "mark_registration_id")
    private MarkRegistration markRegistration;

    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;

    public static MarkFrameToMarkRegistration createFromLegacyData(
            final MarkFrame markFrame, final MarkRegistration markRegistration,
            final LocalDate createdOn) {
        final MarkFrameToMarkRegistrationId id = new MarkFrameToMarkRegistrationId(markFrame.getId(), markRegistration.getId());
        return new MarkFrameToMarkRegistration(
                id, markFrame, markRegistration,
                createdOn.atStartOfDay(),
                createdOn.atStartOfDay());
    }

    public static MarkFrameToMarkRegistration createNew(
            final MarkFrame markFrame, final MarkRegistration markRegistration) {
        final LocalDateTime now = LocalDateTime.now();
        final MarkFrameToMarkRegistrationId id = new MarkFrameToMarkRegistrationId(markFrame.getId(), markRegistration.getId());
        return new MarkFrameToMarkRegistration(id, markFrame, markRegistration, now, now);
    }

    public void synchronizeWithLegacyData(final LocalDate createdOn) {
        this.createdAt = createdOn.atStartOfDay();
        this.modifiedAt = this.createdAt;
    }
}
