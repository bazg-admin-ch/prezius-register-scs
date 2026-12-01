package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record ZeichenCompositeKey(long seqNr, int typ) implements Serializable {
}
