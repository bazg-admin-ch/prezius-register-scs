package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;

class PreziusRegistrationDocumentOutdatedEventBuilder extends AvroDomainEventBuilder<PreziusRegistrationDocumentOutdatedEventBuilder, PreziusRegistrationDocumentOutdatedEvent> {

    private PreziusRegistrationDocumentOutdatedEventReferences registrationDocumentOutdatedReferences;

    protected PreziusRegistrationDocumentOutdatedEventBuilder() {
        super(PreziusRegistrationDocumentOutdatedEvent::new);
    }

    public static PreziusRegistrationDocumentOutdatedEventBuilder create() {
        return new PreziusRegistrationDocumentOutdatedEventBuilder();
    }

    public PreziusRegistrationDocumentOutdatedEventBuilder registrationDocumentOutdatedReferences(
            final PreziusRegistrationDocumentOutdatedEventReferences references) {
        registrationDocumentOutdatedReferences = references;
        return this;
    }

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return PreziusRegistrationDocumentOutdatedEvent.TypeRef.SYSTEM_NAME;
    }

    @Override
    protected PreziusRegistrationDocumentOutdatedEventBuilder self() {
        return this;
    }

    @Override
    public PreziusRegistrationDocumentOutdatedEvent build() {
        setReferences(registrationDocumentOutdatedReferences);
        return super.build();
    }
}
