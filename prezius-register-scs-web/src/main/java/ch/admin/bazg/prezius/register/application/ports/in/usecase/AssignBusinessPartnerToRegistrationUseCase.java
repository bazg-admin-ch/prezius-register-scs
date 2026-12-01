package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Validated
public interface AssignBusinessPartnerToRegistrationUseCase {

    void assign(@NotNull String businessPartnerId, @NotNull List<UUID> legacyOwnerIds);
}
