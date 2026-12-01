package ch.admin.bazg.prezius.register.common.generators.event;

import ch.admin.bazg.prezius.event.bpmatching.BusinessPartnerReference;
import ch.admin.bazg.prezius.event.bpmatching.LegacyOwnerReference;
import ch.admin.bazg.prezius.event.bpmatching.PreziusBusinessPartnerMatchedEvent;
import ch.admin.bazg.prezius.event.bpmatching.PreziusBusinessPartnerMatchedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventPublisher;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventType;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class PreziusBusinessPartnerMatchedEventGenerator {

    public PreziusBusinessPartnerMatchedEvent generate(final String businessPartnerId, final List<UUID> legacyOwnerIds) {
        return PreziusBusinessPartnerMatchedEvent
                .newBuilder()
                .setIdentity(AvroDomainEventIdentity
                                     .newBuilder()
                                     .setEventId("12345678")
                                     .setIdempotenceId("abcdefgh")
                                     .setCreated(Instant.now())
                                     .build())
                .setType(AvroDomainEventType
                                 .newBuilder()
                                 .setName("PreziusBusinessPartnerMatchedEvent")
                                 .setVersion("1.0.0")
                                 .build())
                .setPublisher(AvroDomainEventPublisher
                                      .newBuilder()
                                      .setSystem("Dazit")
                                      .setService("Prezius")
                                      .build())
                .setReferences(PreziusBusinessPartnerMatchedEventReferences
                                       .newBuilder()
                                       .setBusinessPartnerReference(BusinessPartnerReference
                                                                            .newBuilder()
                                                                            .setBusinessPartnerId(businessPartnerId)
                                                                            .build())
                                       .setLegacyOwnerReferences(legacyOwnerIds
                                                                         .stream().map(Object::toString)
                                                                         .map(id -> LegacyOwnerReference.newBuilder().setLegacyOwnerId(id).build())
                                                                         .collect(Collectors.toList()))
                                       .build())
                .setDomainEventVersion("1.0.0")
                .build();
    }
}
