package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record ZuRahmenCompositeKey(long ramSeqNr, long zeiSeqNr, int zeiTyp) implements Serializable {
}
