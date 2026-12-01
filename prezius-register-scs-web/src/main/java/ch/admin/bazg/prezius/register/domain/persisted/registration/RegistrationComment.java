package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Builder(toBuilder = true)
public class RegistrationComment {

    @Id
    private final UUID id = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_id", nullable = false)
    private Registration registration;

    @Column(nullable = false)
    private String comment;

    @Embedded
    @AttributeOverride(name = "fullName", column = @Column(name = "created_by_full_name"))
    @AttributeOverride(name = "preferredUsername", column = @Column(name = "created_by_preferred_username"))
    @AttributeOverride(name = "system", column = @Column(name = "created_by_system"))
    private UserAuditMetadata createdBy;

    private LocalDateTime createdAt;

    public static RegistrationComment createNew(
            final Registration registration,
            final String comment,
            final UserAuditMetadata createdBy) {
        return RegistrationComment.builder()
                .registration(registration)
                .comment(comment)
                .createdBy(createdBy)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
