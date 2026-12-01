package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED) // For JPA
@Getter
@EqualsAndHashCode
@Embeddable
public class MarkDescriptorToMarkRegistrationId implements Serializable {

    private UUID markDescriptorId;
    private UUID markRegistrationId;

}
