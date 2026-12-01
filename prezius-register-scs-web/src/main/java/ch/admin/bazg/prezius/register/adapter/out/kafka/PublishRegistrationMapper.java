package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommandPayload;
import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommandReferences;
import ch.admin.bazg.prezius.command.registration.v1.RegistrationPublicationTriggerType;
import ch.admin.bazg.prezius.command.registration.v1.RegistrationReference;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface PublishRegistrationMapper {

    default RegistrationPublicationTriggerType toAvroTriggerType(final RegistrationChangeType trigger) {
        return switch (trigger) {
            case REGISTRATION -> RegistrationPublicationTriggerType.REGISTRATION;
            case RENEWAL -> RegistrationPublicationTriggerType.RENEWAL;
            case DELETION -> RegistrationPublicationTriggerType.DELETION;
            case BUSINESS_PARTNER_CHANGE, TRANSFER_OF_MARK ->
                    throw new IllegalArgumentException("Change type " + trigger + " is not published via PreziusPublishRegistrationCommand");
        };
    }

    default PreziusPublishRegistrationCommandReferences toAvroReferences(final Registration registration) {
        return PreziusPublishRegistrationCommandReferences.newBuilder()
                .setRegistrationReference(RegistrationReference.newBuilder()
                        .setRegistrationId(registration.getId().toString())
                        .build())
                .build();
    }

    default PreziusPublishRegistrationCommandPayload toAvroPayload(final RegistrationChangeType trigger, final UUID triggeredByApplicationId) {
        return PreziusPublishRegistrationCommandPayload.newBuilder()
                .setTriggerType(toAvroTriggerType(trigger))
                .setTriggeredByApplicationId(triggeredByApplicationId != null ? triggeredByApplicationId.toString() : null)
                .build();
    }
}
