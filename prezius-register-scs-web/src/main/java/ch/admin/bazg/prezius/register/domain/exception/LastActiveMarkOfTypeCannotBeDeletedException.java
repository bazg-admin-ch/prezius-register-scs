package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

import java.util.UUID;

public class LastActiveMarkOfTypeCannotBeDeletedException extends PreziusBusinessLogicException {

    private static final String MESSAGE = "Registration %s of type %s cannot be deleted: it is the business partner's only active mark of this type";

    public LastActiveMarkOfTypeCannotBeDeletedException(final UUID registrationId, final MarkType markType) {
        super(MESSAGE.formatted(registrationId, markType));
    }
}
