package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommand;
import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommandPayload;
import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommandReferences;
import ch.admin.bit.jeap.command.avro.AvroCommandBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;

import java.util.UUID;

class PreziusPublishRegistrationCommandBuilder extends AvroCommandBuilder<PreziusPublishRegistrationCommandBuilder, PreziusPublishRegistrationCommand> {

    private PreziusPublishRegistrationCommandReferences references;
    private PreziusPublishRegistrationCommandPayload payload;

    private PreziusPublishRegistrationCommandBuilder() {
        super(PreziusPublishRegistrationCommand::new);
    }

    static PreziusPublishRegistrationCommandBuilder create() {
        return new PreziusPublishRegistrationCommandBuilder();
    }

    @Override
    protected String getServiceName() {
        return KafkaProducerContractConfig.SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return PreziusPublishRegistrationCommand.TypeRef.SYSTEM_NAME;
    }

    @Override
    protected PreziusPublishRegistrationCommandBuilder self() {
        return this;
    }

    PreziusPublishRegistrationCommandBuilder references(final PreziusPublishRegistrationCommandReferences references) {
        this.references = references;
        return this;
    }

    PreziusPublishRegistrationCommandBuilder payload(final PreziusPublishRegistrationCommandPayload payload) {
        this.payload = payload;
        return this;
    }

    @Override
    public PreziusPublishRegistrationCommand build() {
        if (references == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusPublishRegistrationCommandBuilder.references");
        }
        if (payload == null) {
            throw AvroMessageBuilderException.propertyNull("PreziusPublishRegistrationCommandBuilder.payload");
        }
        // Generated once per command; the persisted outbox message keeps it on every resend.
        idempotenceId(UUID.randomUUID().toString());
        setReferences(references);
        setPayload(payload);
        return super.build();
    }
}
