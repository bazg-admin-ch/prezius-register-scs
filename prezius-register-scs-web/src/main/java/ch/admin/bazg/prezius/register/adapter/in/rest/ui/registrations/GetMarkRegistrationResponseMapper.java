package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.BlockReasonDto;
import ch.admin.bazg.prezius.register.api.ui.model.ContainedLicenceRegistrationDto;
import ch.admin.bazg.prezius.register.api.ui.model.GetMarkRegistrationResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.LicenceType;
import ch.admin.bazg.prezius.register.api.ui.model.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.util.Pair;

@Mapper(componentModel = "spring", uses = RegistrationActionMapper.class)
abstract class GetMarkRegistrationResponseMapper {

    @Mapping(source = "markRegistration.id", target = "id")
    @Mapping(source = "markRegistration.businessId", target = "businessId")
    @Mapping(source = "businessPartner.addressCountry", target = "businessPartnerCountry")
    @Mapping(source = "businessPartner.name", target = "businessPartnerName")
    @Mapping(source = "businessPartner.businessType", target = "businessPartnerBusinessType")
    @Mapping(source = "businessPartner.addressStreetAndNumber", target = "businessPartnerStreet")
    @Mapping(source = "businessPartner.addressZipCode", target = "businessPartnerZipCode")
    @Mapping(source = "businessPartner.technicalId", target = "businessPartnerId")
    @Mapping(source = "businessPartner.addressCity", target = "businessPartnerCity")
    @Mapping(source = "markRegistration.type", target = "type")
    @Mapping(source = "markRegistration.charactersCombination", target = "charactersCombination")
    @Mapping(source = "markRegistration.numbersCombination", target = "numbersCombination")
    @Mapping(source = "markRegistration.registeredOn", target = "registeredOn")
    @Mapping(source = "markRegistration.expiresOn", target = "expiresOn")
    @Mapping(source = "registrationStatus", target = "status")
    @Mapping(source = "licenceRegistrationPair", target = "licenceRegistration")
    @Mapping(source = "markRegistration.markType", target = "markType")
    @Mapping(source = "deepLinkMap", target = "pdfDeepLink")
    abstract GetMarkRegistrationResponseDto toDto(GetMarkRegistrationQuery.Output output);

    MarkType toMarkType(final ch.admin.bazg.prezius.common.domain.register.MarkType markType) {
        return MarkType.valueOf(markType.name());
    }

    BlockReasonDto toBlockReasonDto(final BlockReason blockReason) {
        return blockReason == null ? null : BlockReasonDto.valueOf(blockReason.name());
    }

    ContainedLicenceRegistrationDto toContainedLicenceRegistrationDto(final Pair<LicenceRegistration, String> licenceRegistrationPair) {
        if (licenceRegistrationPair == null) {return null;}
        final LicenceRegistration licenceRegistration = licenceRegistrationPair.getFirst();
        final String businessPartnerName = licenceRegistrationPair.getSecond();
        return ContainedLicenceRegistrationDto.builder()
                                              .id(licenceRegistration.getId())
                                              .businessId(licenceRegistration.getBusinessId())
                                              .businessPartnerName(businessPartnerName)
                                              .registrationDate(licenceRegistration.getRegisteredOn())
                                              .licenceType(LicenceType.valueOf(licenceRegistration.getLicenceType().getName()))
                                              .build();
    }
}
