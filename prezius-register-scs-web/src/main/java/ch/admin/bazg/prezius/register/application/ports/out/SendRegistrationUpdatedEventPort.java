package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.util.UUID;

public interface SendRegistrationUpdatedEventPort {

    void sendRegistrationUpdatedEvent(Registration registration);
    void sendRegistrationUpdatedEvent(Registration registration, final UUID applicationId);
}
