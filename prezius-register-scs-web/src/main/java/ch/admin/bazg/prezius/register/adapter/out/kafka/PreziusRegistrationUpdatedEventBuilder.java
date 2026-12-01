package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;

class PreziusRegistrationUpdatedEventBuilder extends AvroDomainEventBuilder<PreziusRegistrationUpdatedEventBuilder, PreziusRegistrationUpdatedEvent> {

    private PreziusRegistrationUpdatedEventReferences registrationUpdatedReference;

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return PreziusRegistrationUpdatedEvent.TypeRef.SYSTEM_NAME;
    }

    @Override
    protected PreziusRegistrationUpdatedEventBuilder self() {
        return this;
    }

    protected PreziusRegistrationUpdatedEventBuilder() {
        super(PreziusRegistrationUpdatedEvent::new);
    }

    public static PreziusRegistrationUpdatedEventBuilder create() {
        return new PreziusRegistrationUpdatedEventBuilder();
    }

    public PreziusRegistrationUpdatedEventBuilder registrationUpdatedReference(final PreziusRegistrationUpdatedEventReferences registrationUpdatedEventReferences) {
        registrationUpdatedReference = registrationUpdatedEventReferences;
        return this;
    }

    @Override
    public PreziusRegistrationUpdatedEvent build() {
        setReferences(registrationUpdatedReference);
        return super.build();
    }

}
