package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationCreatedReference;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ValueMapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface RegistrationCreatedMapper {

    @Mapping(target = "registrationId", source = "registration.id")
    @Mapping(target = "businessPartnerId", source = "registration.businessPartner.id")
    @Mapping(target = "subtype", source = "registration.detailType")
    @Mapping(target = "isPrimaryRegistration", source = "isPrimaryRegistration")
    @Mapping(target = "createdByApplicationId", expression = "java(createdByApplicationId != null ? createdByApplicationId.toString() : null)")
    RegistrationCreatedReference toRegistrationReference(final Registration registration, final boolean isPrimaryRegistration, final UUID createdByApplicationId);

    default PreziusRegistrationCreatedEventReferences toAvroReferences(final Registration registration, final boolean isPrimaryRegistration, final UUID createdByApplicationId) {
        return PreziusRegistrationCreatedEventReferences.newBuilder()
                .setRegistrationReference(toRegistrationReference(registration, isPrimaryRegistration, createdByApplicationId))
                .build();
    }

    RegistrationSubtype mapMarkType(final MarkType registrationSubType);

    @ValueMapping(target = "PURCHASE_LICENCE", source = "PURCHASE_REGISTRATION")
    RegistrationSubtype mapLicenceType(final LicenceType registrationSubType);

    default RegistrationSubtype mapToAvroSubType(final RegistrationDetailType registrationDetailType) {
        return switch (registrationDetailType) {
            case final MarkType markType -> mapMarkType(markType);
            case final LicenceType licenceType -> mapLicenceType(licenceType);
            default -> throw new IllegalArgumentException("Unknown registrationSubType: " + registrationDetailType);
        };
    }

}
