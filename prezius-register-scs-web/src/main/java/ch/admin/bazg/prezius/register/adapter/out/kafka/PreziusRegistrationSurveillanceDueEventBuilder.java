package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEvent;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventPayload;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventReferences;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventBuilder;

class PreziusRegistrationSurveillanceDueEventBuilder extends AvroDomainEventBuilder<PreziusRegistrationSurveillanceDueEventBuilder, PreziusRegistrationSurveillanceDueEvent> {

    private PreziusRegistrationSurveillanceDueEventReferences registrationSurveillanceDueReferences;
    private PreziusRegistrationSurveillanceDueEventPayload registrationSurveillanceDuePayload;

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return PreziusRegistrationSurveillanceDueEvent.TypeRef.SYSTEM_NAME;
    }

    @Override
    protected PreziusRegistrationSurveillanceDueEventBuilder self() {
        return this;
    }

    protected PreziusRegistrationSurveillanceDueEventBuilder() {
        super(PreziusRegistrationSurveillanceDueEvent::new);
    }

    public static PreziusRegistrationSurveillanceDueEventBuilder create() {
        return new PreziusRegistrationSurveillanceDueEventBuilder();
    }

    public PreziusRegistrationSurveillanceDueEventBuilder registrationSurveillanceDueReferences(final PreziusRegistrationSurveillanceDueEventReferences registrationSurveillanceDueReferences) {
        this.registrationSurveillanceDueReferences = registrationSurveillanceDueReferences;
        return this;
    }

    public PreziusRegistrationSurveillanceDueEventBuilder registrationSurveillanceDuePayload(final PreziusRegistrationSurveillanceDueEventPayload registrationSurveillanceDuePayload) {
        this.registrationSurveillanceDuePayload = registrationSurveillanceDuePayload;
        return this;
    }

    @Override
    public PreziusRegistrationSurveillanceDueEvent build() {
        setReferences(registrationSurveillanceDueReferences);
        setPayload(registrationSurveillanceDuePayload);
        return super.build();
    }

}
