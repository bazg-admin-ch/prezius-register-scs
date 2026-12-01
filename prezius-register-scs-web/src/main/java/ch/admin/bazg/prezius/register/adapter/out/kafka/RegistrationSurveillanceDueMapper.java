package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventPayload;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventReferences;
import ch.admin.bazg.prezius.RegistrationReference;
import ch.admin.bazg.prezius.RegistrationSubtype;
import ch.admin.bazg.prezius.SurveillanceDueBusinessPartnerReference;
import ch.admin.bazg.prezius.SurveillanceRegistration;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface RegistrationSurveillanceDueMapper {

    @Mapping(target = "registrationId", source = "id")
    @Mapping(target = "registrationBusinessId", source = "businessId")
    @Mapping(target = "subtype", source = "detailType")
    RegistrationReference toRegistrationReference(final Registration registration);

    @Mapping(target = "type", constant = "BusinessPartner")
    @Mapping(target = "businessPartnerId", source = "businessPartnerId")
    SurveillanceDueBusinessPartnerReference toBusinessPartnerReference(final OnboardedBusinessPartner businessPartner);

    default PreziusRegistrationSurveillanceDueEventReferences toAvroReferences(final Registration triggeringRegistration) {
        return PreziusRegistrationSurveillanceDueEventReferences.newBuilder()
                .setRegistrationReference(toRegistrationReference(triggeringRegistration))
                .setBusinessPartnerReference(toBusinessPartnerReference(triggeringRegistration.getBusinessPartner()))
                .build();
    }

    @Mapping(target = "registrationId", source = "id")
    @Mapping(target = "detailType", source = "detailType")
    SurveillanceRegistration toSurveillanceRegistration(final Registration registration);

    List<SurveillanceRegistration> toSurveillanceRegistrations(final List<Registration> registrations);

    default PreziusRegistrationSurveillanceDueEventPayload toAvroPayload(final List<Registration> businessPartnerRegistrations) {
        return PreziusRegistrationSurveillanceDueEventPayload.newBuilder()
                .setBusinessPartnerRegistrations(toSurveillanceRegistrations(businessPartnerRegistrations))
                .build();
    }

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
