package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;

import java.util.UUID;

public interface SendPublishRegistrationCommandPort {

    void sendPublishRegistrationCommand(Registration registration, RegistrationChangeType trigger, UUID triggeredByApplicationId);
}
