package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.bpmatching.PreziusBusinessPartnerMatchedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageConsumerContracts;
import ch.admin.ezv.datahub.businesspartner.infrastructure.kafka.event.DatahubBusinesspartnerCreatedEvent;
import ch.admin.ezv.datahub.businesspartner.infrastructure.kafka.event.DatahubBusinesspartnerUpdatedEvent;
import org.springframework.context.annotation.Configuration;

@JeapMessageConsumerContracts({
        DatahubBusinesspartnerCreatedEvent.TypeRef.class,
        DatahubBusinesspartnerUpdatedEvent.TypeRef.class,
        PreziusApplicationApprovedEvent.TypeRef.class,
        PreziusBusinessPartnerMatchedEvent.TypeRef.class
})
@Configuration
class KafkaContractConfig {
}
