package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@AllArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@EqualsAndHashCode
@Embeddable
public class MarkFrameToMarkRegistrationId implements Serializable {

    private UUID markFrameId;
    private UUID markRegistrationId;

}
