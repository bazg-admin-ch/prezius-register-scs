package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationApplication;

import java.util.UUID;

public interface GetRegistrationApplicationPort {

    RegistrationApplication getById(UUID applicationId);
}
