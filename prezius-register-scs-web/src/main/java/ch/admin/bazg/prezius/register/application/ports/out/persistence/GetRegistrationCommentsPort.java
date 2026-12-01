package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;

import java.util.List;
import java.util.UUID;

public interface GetRegistrationCommentsPort {

    List<RegistrationComment> getCommentsByRegistrationId(UUID registrationId);
}
