package ch.admin.bazg.prezius.register.application.ports.in.query;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface GetRegistrationCommentsQuery {

    List<RegistrationComment> getCommentsByRegistrationId(@NotNull UUID registrationId);
}
