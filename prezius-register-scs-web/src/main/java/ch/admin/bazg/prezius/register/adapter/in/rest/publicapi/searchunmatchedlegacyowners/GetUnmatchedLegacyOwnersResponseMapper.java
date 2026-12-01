package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.searchunmatchedlegacyowners;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.publicapi.model.GetUnmatchedLegacyOwnersResponseDto;
import ch.admin.bazg.prezius.register.publicapi.model.LegacyOwnerDto;
import ch.admin.bazg.prezius.register.publicapi.model.RegistrationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
interface GetUnmatchedLegacyOwnersResponseMapper {

    @Mapping(source = "legacyOwners", target = "items")
    GetUnmatchedLegacyOwnersResponseDto toResponseDto(int totalCount, int pageIndex, int pageSize, List<LegacyOwner> legacyOwners);

    @Mapping(source = "legacyOwner.addressCity", target = "city")
    @Mapping(source = "legacyOwner.addressCountry", target = "country")
    @Mapping(source = "legacyOwner.addressZipCode", target = "zipcode")
    LegacyOwnerDto toLegacyOwnerDto(LegacyOwner legacyOwner);

    @Mapping(source = "registration", target = "subType", qualifiedByName = "toSubType")
    RegistrationDto toLegacyOwnerDto(Registration registration);

    @Named("toSubType")
    default String toSubType(final Registration registration) {
        return registration.getDetailType().toString();
    }
}
