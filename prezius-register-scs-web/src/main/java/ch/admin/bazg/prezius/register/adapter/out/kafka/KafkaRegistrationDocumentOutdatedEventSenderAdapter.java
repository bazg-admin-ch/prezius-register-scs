package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationDocumentOutdatedEventPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class KafkaRegistrationDocumentOutdatedEventSenderAdapter implements SendRegistrationDocumentOutdatedEventPort {

    private final TransactionalOutbox outbox;
    private final RegistrationDocumentOutdatedMapper registrationDocumentOutdatedMapper;

    @Override
    @Transactional
    public void sendRegistrationDocumentOutdatedEvent(final Registration registration) {
        final var event = PreziusRegistrationDocumentOutdatedEventBuilder.create()
                .registrationDocumentOutdatedReferences(registrationDocumentOutdatedMapper.toAvroReferences(registration))
                .idempotenceId(UUID.randomUUID().toString())
                .build();
        outbox.sendMessage(event, PreziusRegistrationDocumentOutdatedEvent.TypeRef.DEFAULT_TOPIC);
    }
}
