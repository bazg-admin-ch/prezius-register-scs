package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

@Validated
public interface RepublishRegistrationUpdatedEventsUseCase {

    void process(@Nullable @Size(min = 1) List<UUID> registrationIdFilter);

}
