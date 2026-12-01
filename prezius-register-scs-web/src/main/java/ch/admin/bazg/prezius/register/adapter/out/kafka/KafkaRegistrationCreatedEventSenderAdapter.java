package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class KafkaRegistrationCreatedEventSenderAdapter implements SendRegistrationCreatedEventPort {

    private final TransactionalOutbox outbox;
    private final RegistrationCreatedMapper registrationCreatedMapper;

    @Override
    @Transactional
    public void sendRegistrationCreatedEvent(final Registration registration, final UUID applicationId, final boolean isPrimaryRegistration) {
        final var event = PreziusRegistrationCreatedEventBuilder.create()
                                                                .registrationCreatedReference(registrationCreatedMapper.toAvroReferences(registration, isPrimaryRegistration, applicationId))
                                                                .idempotenceId(registration.getId().toString())
                                                                .build();
        outbox.sendMessage(event, PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC);
    }
}
