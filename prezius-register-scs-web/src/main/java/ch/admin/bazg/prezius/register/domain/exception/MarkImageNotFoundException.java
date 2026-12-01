package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

public class MarkImageNotFoundException extends PreziusNotFoundException {

    private static final String MESSAGE = "Mark image not found for markType %s and sequence number %d";

    public MarkImageNotFoundException(final MarkType markType, final long shabSequenceNumber) {
        super(MESSAGE.formatted(markType, shabSequenceNumber));
    }
}
