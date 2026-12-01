package ch.admin.bazg.prezius.register.application.ports.in.usecase;

import java.util.UUID;

public interface CreateRegistrationUseCase {

    void create(UUID applicationId);
}
