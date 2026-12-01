package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record BewilligungCompositeKey(long seqNr, int typ) implements Serializable {
}
