package ch.admin.bazg.prezius.register.adapter.in.rest.autorisaziunapi.getregistration;

import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationForAutorisaziunPublicResponseDto;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationForAutorisaziunPublicResponseDtoBusinessPartner;
import ch.admin.bazg.prezius.register.publicapi.model.RegistrationDetailType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;

@Mapper(componentModel = "spring")
interface GetRegistrationForAutorisaziunQueryResponseMapper {
    String ISO_COUNTRY_CODE_CH = "CH";

    Logger log = LoggerFactory.getLogger(GetRegistrationForAutorisaziunQueryResponseMapper.class);

    @Mapping(source = "registration.businessId", target = "businessId")
    @Mapping(source = "registration.detailType", target = "registrationDetailType")
    @Mapping(source = "registration.validFrom", target = "validFrom")
    @Mapping(source = "registration.expiresOn", target = "expiresOn", qualifiedByName = "toExpiresOn")
    @Mapping(source = "registrationStatus", target = "active")
    @Mapping(source = "businessPartner", target = "businessPartner")
    GetRegistrationForAutorisaziunPublicResponseDto toResponseDto(GetRegistrationQuery.Output output);

    @Mapping(source = "matchedBusinessPartnerId", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(target = "postalCode", expression = "java(sanitizePostalCode(businessPartner.getAddressZipCode()))")
    @Mapping(target = "countryIsoCode", expression = "java(toIsoCountryCode(businessPartner.getAddressZipCode(), businessPartner.getAddressCountry(), businessPartner.getTechnicalId()))")
    GetRegistrationForAutorisaziunPublicResponseDtoBusinessPartner toResponseDtoBusinessPartner(BusinessPartner businessPartner);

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

    default boolean toActive(final RegistrationStatus registrationStatus) {
        return registrationStatus == RegistrationStatus.ACTIVE;
    }

    default String toIsoCountryCode(final String zipCode, final String addressCountry, final String businessPartnerId) {
        // when businessPartnerData is not from legacy_owner then the addressCountry should already contain the ISO code
        if (isValidIsoCountryCode(addressCountry)) {
            return addressCountry;
        }

        if (zipCode == null || zipCode.isBlank()) {
            throw new IllegalArgumentException("Unable to derive country ISO code for business partner [%s]: zipCode is null or empty.".formatted(businessPartnerId));
        }

        if (zipCode.length() >= 2) {
            final String potentialIsoCode = zipCode.substring(0, 2).toUpperCase();
            if (isValidIsoCountryCode(potentialIsoCode)) {
                return potentialIsoCode;
            }
        }

        if ((addressCountry == null || addressCountry.isBlank()) && zipCode.length() == 4) {
            return ISO_COUNTRY_CODE_CH;
        }

        throw new IllegalStateException("Unable to derive country ISO code for business partner [%s]: zipCode [%s] does not match any known pattern".formatted(businessPartnerId, zipCode));
    }

    private boolean isValidIsoCountryCode(final String isoCountryCode) {
        return Arrays.asList(Locale.getISOCountries()).contains(isoCountryCode);
    }

    default String sanitizePostalCode(final String zipCode) {
        if (zipCode == null || zipCode.isBlank()) {
            return zipCode;
        }

        if (zipCode.length() >= 3 && zipCode.charAt(2) == '-') {
            final String potentialIsoCode = zipCode.substring(0, 2).toUpperCase();
            if (isValidIsoCountryCode(potentialIsoCode)) {
                return zipCode.substring(3);
            }
        }

        return zipCode;
    }

    @Named("toExpiresOn")
    default LocalDate toExpiresOn(final LocalDate expiresOn) {
        return expiresOn != null ? expiresOn : LocalDate.of(2999, 12, 31);
    }
}
