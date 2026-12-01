package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;

import java.util.UUID;

public interface DeleteRegistrationChangeLogPort {
    void deleteByRegistrationIdAndChangeTypeAndTrigger(UUID registrationId, RegistrationChangeType changeType, RegistrationChangeTrigger trigger);
}
