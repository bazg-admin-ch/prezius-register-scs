package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.BlockReasonDto;
import ch.admin.bazg.prezius.register.api.ui.model.ContainedMarkRegistrationDto;
import ch.admin.bazg.prezius.register.api.ui.model.GetLicenceRegistrationResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.LicenceType;
import ch.admin.bazg.prezius.register.api.ui.model.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetLicenceRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = RegistrationActionMapper.class)
abstract class GetLicenceRegistrationResponseMapper {

    @Mapping(source = "licenceRegistration.id", target = "id")
    @Mapping(source = "licenceRegistration.businessId", target = "businessId")
    @Mapping(source = "businessPartner.name", target = "businessPartnerName")
    @Mapping(source = "businessPartner.businessType", target = "businessPartnerBusinessType")
    @Mapping(source = "businessPartner.addressStreetAndNumber", target = "businessPartnerStreet")
    @Mapping(source = "businessPartner.addressZipCode", target = "businessPartnerZipCode")
    @Mapping(source = "businessPartner.addressCity", target = "businessPartnerCity")
    @Mapping(source = "businessPartner.technicalId", target = "businessPartnerId")
    @Mapping(source = "licenceRegistration.type", target = "type")
    @Mapping(source = "registrationStatus", target = "status")
    @Mapping(source = "licenceRegistration.registeredOn", target = "registeredOn")
    @Mapping(source = "licenceRegistration.expiresOn", target = "expiresOn")
    @Mapping(source = "licenceRegistration.licenceType", target = "licenceType")
    @Mapping(source = "businessPartner.addressCountry", target = "businessPartnerCountry")
    @Mapping(source = "deepLinkMap", target = "pdfDeepLink")
    abstract GetLicenceRegistrationResponseDto toDto(GetLicenceRegistrationQuery.Output output);


    LicenceType toLicenceType(final ch.admin.bazg.prezius.common.domain.register.LicenceType licenceType) {
        return LicenceType.valueOf(licenceType.name());
    }

    BlockReasonDto toBlockReasonDto(final BlockReason blockReason) {
        return blockReason == null ? null : BlockReasonDto.valueOf(blockReason.name());
    }

    ContainedMarkRegistrationDto toContainedMarkRegistrationDto(final GetLicenceRegistrationQuery.ContainerMarkRegistrationOutput containedMarkRegistrationOutput) {
        final MarkRegistration markRegistration = containedMarkRegistrationOutput.markRegistration();
        return ContainedMarkRegistrationDto.builder()
                                           .id(markRegistration.getId())
                                           .businessId(markRegistration.getBusinessId())
                                           .businessPartnerName(containedMarkRegistrationOutput.businessPartnerName())
                                           .imageUrl(containedMarkRegistrationOutput.imageUrl())
                                           .markType(MarkType.valueOf(markRegistration.getMarkType().getName()))
                                           .registeredOn(markRegistration.getRegisteredOn())
                                           .build();
    }
}
