package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDateTime;

@Embeddable
public record InhaberJnCompositeKey(String jnNotes, LocalDateTime jnDateTime, Long seqNr) implements Serializable {

    // We save the composite key reference as a single String in RegistrationChangeLog for easy fetching
    public String asString() {
        return jnNotes + "/" + jnDateTime + "/" + seqNr;
    }
}
