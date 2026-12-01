package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEvent;
import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommand;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageProducerContracts;
import org.springframework.context.annotation.Configuration;

@JeapMessageProducerContracts(value = {
        PreziusRegistrationUpdatedEvent.TypeRef.class,
        PreziusRegistrationCreatedEvent.TypeRef.class,
        PreziusRegistrationDocumentOutdatedEvent.TypeRef.class,
        PreziusRegistrationSurveillanceDueEvent.TypeRef.class,
        NotificationCreateNotificationCommand.TypeRef.class,
        PreziusPublishRegistrationCommand.TypeRef.class
})
@Configuration
class KafkaProducerContractConfig {
    public static final String SERVICE_NAME = "prezius-register-scs";
}
