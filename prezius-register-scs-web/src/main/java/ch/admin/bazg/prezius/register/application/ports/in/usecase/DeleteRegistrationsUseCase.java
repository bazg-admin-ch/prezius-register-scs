package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface DeleteRegistrationsUseCase {
    void delete(@NotNull UUID applicationId);

    void delete(@NotNull UUID registrationId, @NotNull RegistrationChangeTrigger trigger);
}
