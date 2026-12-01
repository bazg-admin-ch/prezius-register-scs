package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.getregistration;

import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationPublicResponseDto;
import ch.admin.bazg.prezius.register.publicapi.model.RegistrationDetailType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface GetRegistrationQueryResponseMapper {

    @Mapping(source = "registration.id", target = "id")
    @Mapping(source = "registration.businessId", target = "businessId")
    @Mapping(source = "registration.pdfDocumentId.en", target = "documentIdEn")
    @Mapping(source = "registration.pdfDocumentId.de", target = "documentIdDe")
    @Mapping(source = "registration.pdfDocumentId.fr", target = "documentIdFr")
    @Mapping(source = "registration.pdfDocumentId.it", target = "documentIdIt")
    @Mapping(source = "businessPartner", target = "businessPartnerId")
    @Mapping(source = "businessPartner.name", target = "businessPartnerName")
    @Mapping(source = "businessPartner.addressStreetAndNumber", target = "businessPartnerStreet")
    @Mapping(source = "businessPartner.addressZipCode", target = "businessPartnerZipCode")
    @Mapping(source = "businessPartner.addressCity", target = "businessPartnerCity")
    @Mapping(source = "registration.registeredOn", target = "registeredOn")
    @Mapping(source = "registration.appliedOn", target = "appliedOn")
    @Mapping(source = "registration.expiresOn", target = "expiresOn")
    @Mapping(source = "registration.lastRenewalOn", target = "lastRenewalOn")
    @Mapping(source = "registration.deletedOn", target = "deletedOn")
    @Mapping(source = "registration.modifiedAt", target = "modifiedAt")
    @Mapping(source = "registration.detailType", target = "detailType")
    @Mapping(source = "registrationStatus", target = "status")
    @Mapping(source = "registration", target = "markImageSourceRegistrationId", qualifiedByName = "toMarkImageSourceRegistrationId")
    @Mapping(source = "imageUrl", target = "registrationImageUrl")
    GetRegistrationPublicResponseDto toResponseDto(GetRegistrationQuery.Output output);

    default String toBusinessPartnerId(final BusinessPartner businessPartner) {
        if (businessPartner == null) {
            return null;
        }
        return businessPartner instanceof final OnboardedBusinessPartner onboardedBusinessPartner
                ? onboardedBusinessPartner.getBusinessPartnerId()
                : null;

    }

    default RegistrationDetailType toDetailType(final ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType domainModelEnum) {
        if (domainModelEnum == null) {
            return null;
        }
        try {
            return RegistrationDetailType.fromValue(domainModelEnum.getName());
        } catch (final IllegalArgumentException ex) {
            return null;
        }

    }

    @Named("toMarkImageSourceRegistrationId")
    default UUID toMarkImageSourceRegistrationId(final Registration registration) {
        if (RegistrationType.MARK == registration.getType()) {
            return ((MarkRegistration)registration).getMarkImageSourceRegistrationId();
        } else {
            return null;
        }
    }

}