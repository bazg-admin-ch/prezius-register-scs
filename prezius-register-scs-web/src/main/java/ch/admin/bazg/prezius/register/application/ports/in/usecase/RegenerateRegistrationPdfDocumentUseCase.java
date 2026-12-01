package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface RegenerateRegistrationPdfDocumentUseCase {

    void process(@NotNull UUID registrationId);
}
