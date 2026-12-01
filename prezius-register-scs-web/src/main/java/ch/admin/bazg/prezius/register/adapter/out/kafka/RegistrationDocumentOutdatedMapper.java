package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationDocumentOutdatedReference;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
interface RegistrationDocumentOutdatedMapper {

    @Mapping(target = "registrationId", source = "id")
    @Mapping(target = "subtype", source = "detailType")
    RegistrationDocumentOutdatedReference toRegistrationReference(final Registration registration);

    @Mapping(target = "registrationReference", source = ".")
    PreziusRegistrationDocumentOutdatedEventReferences toAvroReferences(final Registration registration);

    RegistrationSubtype mapMarkType(final MarkType registrationSubType);

    RegistrationSubtype mapLicenceType(final LicenceType registrationSubType);

    default RegistrationSubtype mapToAvroSubType(final RegistrationDetailType registrationDetailType) {
        return switch (registrationDetailType) {
            case final MarkType markType -> mapMarkType(markType);
            case final LicenceType licenceType -> mapLicenceType(licenceType);
            default -> throw new IllegalArgumentException("Unknown registrationDetailType: " + registrationDetailType);
        };
    }
}
