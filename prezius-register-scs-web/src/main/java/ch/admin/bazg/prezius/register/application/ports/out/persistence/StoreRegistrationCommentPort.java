package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;

public interface StoreRegistrationCommentPort {

    RegistrationComment store(RegistrationComment registrationComment);
}

