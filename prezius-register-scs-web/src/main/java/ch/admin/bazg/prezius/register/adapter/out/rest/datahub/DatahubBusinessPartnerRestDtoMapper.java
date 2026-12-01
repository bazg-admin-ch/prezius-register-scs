package ch.admin.bazg.prezius.register.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Optional;

@Mapper(componentModel = "spring")
abstract class DatahubBusinessPartnerRestDtoMapper {

    private static final String BP_PERSON_TYPE = "1";
    private static final String BP_COMPANY_TYPE = "2";
    private static final String UID_COMPANY_ID_TYPE = "ZXG004";

    @Mapping(source = "dto", target = "name", qualifiedByName = "toBusinessPartnerName")
    @Mapping(source = "dto.id", target = "id")
    @Mapping(source = "dto.address.street", target = "addressStreet")
    @Mapping(source = "dto.address.number", target = "addressNumber")
    @Mapping(source = "dto.address.zipCode", target = "addressZipCode")
    @Mapping(source = "dto.address.city", target = "addressCity")
    @Mapping(source = "dto.address.country", target = "addressCountry")
    @Mapping(source = "dto.phoneNumber", target = "phoneNumber")
    @Mapping(source = "dto.email", target = "email")
    @Mapping(source = "dto.correspondenceLanguage", target = "correspondenceLanguage")
    @Mapping(source = "dto", target = "companyName", qualifiedByName = "toCompanyName")
    @Mapping(source = "dto", target = "legalForm", qualifiedByName = "toLegalForm")
    @Mapping(source = "dto", target = "personFirstName", qualifiedByName = "toPersonFirstName")
    @Mapping(source = "dto", target = "personLastName", qualifiedByName = "toPersonLastName")
    @Mapping(source = "dto.company", target = "uid", qualifiedByName = "toUid")
    @Mapping(source = "dto.company", target = "uidValidUntil", qualifiedByName = "toUidValidUntil")
    abstract OnboardedBusinessPartner toModel(final Input input);

    @Named("toBusinessPartnerName")
    protected String toBusinessPartnerName(final DatahubBusinessPartnerRestDto dto) {
        if (dto.businessPartnerType().equals(BP_PERSON_TYPE)) {
            return toName(dto.person());
        } else if (dto.businessPartnerType().equals(BP_COMPANY_TYPE)) {
            return toName(dto.company());
        } else {
            return "";
        }
    }

    @Named("toCompanyName")
    protected String toCompanyName(final DatahubBusinessPartnerRestDto dto) {
        return companyOf(dto).map(CompanyRestDto::name).orElse(null);
    }

    @Named("toLegalForm")
    protected String toLegalForm(final DatahubBusinessPartnerRestDto dto) {
        return companyOf(dto).map(CompanyRestDto::legalForm).orElse(null);
    }

    @Named("toPersonFirstName")
    protected String toPersonFirstName(final DatahubBusinessPartnerRestDto dto) {
        return personOf(dto).map(PersonRestDto::firstName).orElse(null);
    }

    @Named("toPersonLastName")
    protected String toPersonLastName(final DatahubBusinessPartnerRestDto dto) {
        return personOf(dto).map(PersonRestDto::lastName).orElse(null);
    }

    private Optional<CompanyRestDto> companyOf(final DatahubBusinessPartnerRestDto dto) {
        return BP_COMPANY_TYPE.equals(dto.businessPartnerType()) ? Optional.ofNullable(dto.company()) : Optional.empty();
    }

    private Optional<PersonRestDto> personOf(final DatahubBusinessPartnerRestDto dto) {
        return BP_PERSON_TYPE.equals(dto.businessPartnerType()) ? Optional.ofNullable(dto.person()) : Optional.empty();
    }

    protected String toName(final CompanyRestDto companyDto) {
        return Optional.ofNullable(companyDto)
                       .map(CompanyRestDto::name)
                       .orElse("");
    }

    protected String toName(final PersonRestDto personDto) {
        return Optional.ofNullable(personDto)
                       .map(dto -> "%s %s".formatted(personDto.firstName(), personDto.lastName()))
                       .orElse("");
    }

    @Named("toUid")
    protected String toUid(final CompanyRestDto companyDto) {
        return findUidCompanyId(companyDto)
                .map(CompanyIdRestDto::id)
                .orElse(null);
    }

    @Named("toUidValidUntil")
    protected LocalDate toUidValidUntil(final CompanyRestDto companyDto) {
        return findUidCompanyId(companyDto)
                .map(CompanyIdRestDto::validTo)
                .orElse(null);
    }

    private Optional<CompanyIdRestDto> findUidCompanyId(final CompanyRestDto companyDto) {
        return Optional.ofNullable(companyDto)
                       .map(CompanyRestDto::companyIds)
                       .stream()
                       .flatMap(java.util.List::stream)
                       .filter(companyId -> UID_COMPANY_ID_TYPE.equals(companyId.type()))
                       .filter(companyId -> companyId.validFrom() != null)
                       .filter(companyId -> companyId.validTo() != null && !companyId.validTo().isBefore(LocalDate.now()))
                       .max(Comparator.comparing(CompanyIdRestDto::validTo));
    }

    record Input(DatahubBusinessPartnerRestDto dto) {
    }

}
