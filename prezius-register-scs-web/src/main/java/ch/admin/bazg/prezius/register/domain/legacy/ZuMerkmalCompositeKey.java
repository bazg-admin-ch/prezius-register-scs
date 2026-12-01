package ch.admin.bazg.prezius.register.domain.legacy;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record ZuMerkmalCompositeKey(long mrkSeqNr, long zeiSeqNr, int zeiTyp) implements Serializable {
}