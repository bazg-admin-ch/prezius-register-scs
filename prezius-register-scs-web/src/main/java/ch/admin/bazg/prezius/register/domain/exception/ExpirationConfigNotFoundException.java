package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

public class ExpirationConfigNotFoundException extends PreziusBusinessLogicException {

    private static final String MESSAGE = "No expiration configuration found for registration type: %s";

    public ExpirationConfigNotFoundException(final RegistrationDetailType registrationDetailType) {
        super(MESSAGE.formatted(registrationDetailType.getName()));
    }
}
