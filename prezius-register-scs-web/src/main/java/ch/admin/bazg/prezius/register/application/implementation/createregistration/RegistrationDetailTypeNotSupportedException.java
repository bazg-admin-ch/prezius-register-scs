package ch.admin.bazg.prezius.register.application.implementation.createregistration;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

import java.util.Optional;

public class RegistrationDetailTypeNotSupportedException extends PreziusBusinessLogicException {

    private static final String MESSAGE = "The creation of type %s is not yet supported";

    public RegistrationDetailTypeNotSupportedException(final RegistrationDetailType registrationDetailType) {
        super(MESSAGE.formatted(Optional.ofNullable(registrationDetailType).map(RegistrationDetailType::getName).orElse(null)));
    }
}
