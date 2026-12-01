package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

public class RegistrationNotFoundException extends PreziusNotFoundException {

    private static final String MESSAGE = "Registration with id %s not found";

    public RegistrationNotFoundException(final UUID id) {
        super(MESSAGE.formatted(id));
    }
}
