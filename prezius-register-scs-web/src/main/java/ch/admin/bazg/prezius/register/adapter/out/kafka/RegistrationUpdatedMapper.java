package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationUpdatedReference;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ValueMapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface RegistrationUpdatedMapper {

    @Mapping(target = "registrationId", source = "registration.id")
    @Mapping(target = "subtype", source = "registration.detailType")
    @Mapping(target = "updatedByApplicationId", source = "updatedByApplicationId")
    RegistrationUpdatedReference toRegistrationReference(final Registration registration, final UUID updatedByApplicationId);

    default PreziusRegistrationUpdatedEventReferences toAvroReferences(final Registration registration, final UUID updatedByApplicationId) {
        return PreziusRegistrationUpdatedEventReferences.newBuilder()
                                                        .setRegistrationReference(toRegistrationReference(registration, updatedByApplicationId))
                                                        .build();
    }

    RegistrationSubtype mapMarkType(final MarkType registrationSubType);

    @ValueMapping(target = "PURCHASE_LICENCE", source = "PURCHASE_REGISTRATION")
    RegistrationSubtype mapLicenceType(final LicenceType registrationSubType);

    default RegistrationSubtype mapToAvroSubType(final RegistrationDetailType registrationDetailType) {
        return switch (registrationDetailType) {
            case final MarkType markType -> mapMarkType(markType);
            case final LicenceType licenceType -> mapLicenceType(licenceType);
            default -> throw new IllegalArgumentException("Unknown registrationDetailType: " + registrationDetailType);
        };
    }

}
