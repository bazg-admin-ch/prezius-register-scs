package ch.admin.bazg.prezius.register.application.implementation.createregistration;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

public class RequiredRegistrationNotFoundException extends PreziusNotFoundException {

    private static final String MESSAGE = "Required registration with id '%s' for additional registration with detail type '%s' not found.";

    public RequiredRegistrationNotFoundException(final RegistrationDetailType registrationDetailType, final UUID registrationId) {
        super(MESSAGE.formatted(registrationDetailType, registrationId));
    }
}
