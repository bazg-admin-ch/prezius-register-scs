package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.util.UUID;

public interface SendRegistrationCreatedEventPort {

    void sendRegistrationCreatedEvent(Registration registration, UUID applicationId, boolean isPrimaryRegistration);

}
