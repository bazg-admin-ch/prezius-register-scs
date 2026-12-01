package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.RegistrationDetailType;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationsListItemDto;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchRegistrationsUseCase;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
interface RegistrationResponseMapper {

    @Mapping(source = "registration.id", target = "id")
    @Mapping(source = "registration.businessId", target = "businessId")
    @Mapping(source = "businessPartner.name", target = "businessPartnerName")
    @Mapping(source = "businessPartner.businessType", target = "businessPartnerBusinessType")
    @Mapping(source = "registration.type", target = "type")
    @Mapping(source = "registration.detailType", target = "subType")
    @Mapping(source = "registration.registeredOn", target = "registeredOn")
    @Mapping(source = "status", target = "status")
    RegistrationsListItemDto toDto(SearchRegistrationsUseCase.Output output);

    List<RegistrationsListItemDto> toDtoList(Page<SearchRegistrationsUseCase.Output> output);

    default RegistrationDetailType toRegistrationDetailType(final ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType registrationDetailType) {
        return RegistrationDetailType.fromValue(registrationDetailType.getName());
    }
}
