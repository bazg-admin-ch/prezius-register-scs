package ch.admin.bazg.prezius.register.common.generators.event;

import ch.admin.bazg.prezius.event.application.ApplicationApprovedReference;
import ch.admin.bazg.prezius.event.application.ApplicationType;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventPublisher;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventType;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class PreziusApplicationApprovedEventGenerator {

    public PreziusApplicationApprovedEvent generate(final String applicationId) {
        return generate(applicationId, null);
    }

    public PreziusApplicationApprovedEvent generate(final String applicationId, final ApplicationType applicationType) {
        return PreziusApplicationApprovedEvent
                .newBuilder()
                .setIdentity(AvroDomainEventIdentity
                                     .newBuilder()
                                     .setEventId("12345678")
                                     .setIdempotenceId("abcdefgh")
                                     .setCreated(Instant.now())
                                     .build())
                .setType(AvroDomainEventType
                                 .newBuilder()
                                 .setName("PreziusApplicationApprovedEvent")
                                 .setVersion("1.0.0")
                                 .build())
                .setPublisher(AvroDomainEventPublisher
                                      .newBuilder()
                                      .setSystem("Dazit")
                                      .setService("Prezius")
                                      .build())
                .setReferences(PreziusApplicationApprovedReferences
                                       .newBuilder()
                                       .setApplicationApprovedReference(ApplicationApprovedReference
                                                                            .newBuilder()
                                                                            .setApplicationId(applicationId)
                                                                            .setApplicationType(applicationType)
                                                                            .build())
                                       .build())
                .setDomainEventVersion("1.0.0")
                .build();
    }
}
