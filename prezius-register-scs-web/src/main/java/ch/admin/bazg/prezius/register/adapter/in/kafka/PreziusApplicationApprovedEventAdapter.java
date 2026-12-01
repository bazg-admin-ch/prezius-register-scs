package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.ApplicationType;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.DeleteRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.RenewRegistrationsUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class PreziusApplicationApprovedEventAdapter {

    private final CreateRegistrationUseCase createRegistrationUseCase;
    private final RenewRegistrationsUseCase renewRegistrationsUseCase;
    private final DeleteRegistrationsUseCase deleteRegistrationsUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusApplicationApprovedEvent event) {
        final var reference = event.getReferences().getApplicationApprovedReference();
        final ApplicationType applicationType = reference.getApplicationType();
        final UUID applicationId = UUID.fromString(reference.getApplicationId());

        switch (applicationType) {
            case null -> createRegistrationUseCase.create(applicationId);
            case NEW_REGISTRATION -> createRegistrationUseCase.create(applicationId);
            case RENEWAL -> renewRegistrationsUseCase.renew(applicationId);
            case DELETION -> deleteRegistrationsUseCase.delete(applicationId);
        }
    }
}
