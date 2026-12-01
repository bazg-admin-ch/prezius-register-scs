package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEvent;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationSurveillanceDueEventPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class KafkaRegistrationSurveillanceDueEventSenderAdapter implements SendRegistrationSurveillanceDueEventPort {

    private final TransactionalOutbox outbox;
    private final RegistrationSurveillanceDueMapper registrationSurveillanceDueMapper;

    @Override
    public void sendRegistrationSurveillanceDueEvent(final Registration triggeringRegistration, final List<Registration> businessPartnerRegistrations) {
        final var event = PreziusRegistrationSurveillanceDueEventBuilder.create()
                                                                        .registrationSurveillanceDueReferences(registrationSurveillanceDueMapper.toAvroReferences(triggeringRegistration))
                                                                        .registrationSurveillanceDuePayload(registrationSurveillanceDueMapper.toAvroPayload(businessPartnerRegistrations))
                                                                        .idempotenceId(UUID.randomUUID().toString())
                                                                        .build();
        outbox.sendMessage(event, PreziusRegistrationSurveillanceDueEvent.TypeRef.DEFAULT_TOPIC);
    }
}
