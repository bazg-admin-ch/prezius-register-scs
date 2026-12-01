package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;

class PreziusRegistrationCreatedEventBuilder extends AvroDomainEventBuilder<PreziusRegistrationCreatedEventBuilder, PreziusRegistrationCreatedEvent> {

    private PreziusRegistrationCreatedEventReferences registrationUpdatedReference;

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return PreziusRegistrationCreatedEvent.TypeRef.SYSTEM_NAME;
    }

    @Override
    protected PreziusRegistrationCreatedEventBuilder self() {
        return this;
    }

    protected PreziusRegistrationCreatedEventBuilder() {
        super(PreziusRegistrationCreatedEvent::new);
    }

    public static PreziusRegistrationCreatedEventBuilder create() {
        return new PreziusRegistrationCreatedEventBuilder();
    }

    public PreziusRegistrationCreatedEventBuilder registrationCreatedReference(final PreziusRegistrationCreatedEventReferences registrationCreatedEventReferences) {
        registrationUpdatedReference = registrationCreatedEventReferences;
        return this;
    }

    @Override
    public PreziusRegistrationCreatedEvent build() {
        setReferences(registrationUpdatedReference);
        return super.build();
    }

}
