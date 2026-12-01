package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;

public interface StoreRegistrationChangeLogPort {

    RegistrationChangeLog store(RegistrationChangeLog registrationChangeLog);
}
