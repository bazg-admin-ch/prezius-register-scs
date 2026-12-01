package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class KafkaRegistrationUpdatedEventSenderAdapter implements SendRegistrationUpdatedEventPort {

    private final TransactionalOutbox outbox;
    private final RegistrationUpdatedMapper registrationUpdatedMapper;

    @Override
    @Transactional
    public void sendRegistrationUpdatedEvent(final Registration registration) {
        sendRegistrationUpdatedEvent(registration, null);
    }

    @Override
    @Transactional
    public void sendRegistrationUpdatedEvent(final Registration registration, final UUID applicationId) {
        final var event = PreziusRegistrationUpdatedEventBuilder.create()
                                                                .registrationUpdatedReference(registrationUpdatedMapper.toAvroReferences(registration, applicationId))
                                                                .idempotenceId(UUID.randomUUID().toString())
                                                                .build();
        outbox.sendMessage(event, PreziusRegistrationUpdatedEvent.TypeRef.DEFAULT_TOPIC);
    }
}
