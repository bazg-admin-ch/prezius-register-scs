package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommand;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class KafkaPublishRegistrationCommandSenderAdapter implements SendPublishRegistrationCommandPort {

    private final TransactionalOutbox outbox;
    private final PublishRegistrationMapper publishRegistrationMapper;

    @Override
    public void sendPublishRegistrationCommand(final Registration registration, final RegistrationChangeType trigger, final UUID triggeredByApplicationId) {
        final var command = PreziusPublishRegistrationCommandBuilder.create()
                .references(publishRegistrationMapper.toAvroReferences(registration))
                .payload(publishRegistrationMapper.toAvroPayload(trigger, triggeredByApplicationId))
                .build();
        outbox.sendMessage(command, PreziusPublishRegistrationCommand.TypeRef.DEFAULT_TOPIC);
    }
}
