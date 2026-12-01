package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

public class LegacyOwnerNotFoundException extends PreziusNotFoundException {

    private static final String MESSAGE = "LegacyOwner with legacySequenceNumber %s not found";

    public LegacyOwnerNotFoundException(final UUID id) {
        super(MESSAGE.formatted(id));
    }
}
