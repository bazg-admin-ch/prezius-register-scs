package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

public interface SendRegistrationDocumentOutdatedEventPort {

    void sendRegistrationDocumentOutdatedEvent(Registration registration);
}
