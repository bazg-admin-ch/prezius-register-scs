package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

public interface StoreRegistrationPort {

    Registration store(Registration registration);

    Registration storeAndFlush(Registration registration);
}
