package ch.admin.bazg.prezius.register.adapter.out.rest.application;

import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationApplicationDto;
import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationApplication;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
interface RegistrationApplicationDtoMapper {

    @Mapping(target = "id", source = "applicationId")
    RegistrationApplication toModel(RegistrationApplicationDto applicationDto, UUID applicationId);

    default RegistrationDetailType mapToCommonDetailType(final ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationDetailType registrationDetailType) {
        return switch (registrationDetailType) {
            case RESPONSIBILITY_MARK -> MarkType.RESPONSIBILITY_MARK;
            case MELTERS_MARK -> MarkType.MELTERS_MARK;
            case INDIVIDUAL_MELTERS_MARK -> MarkType.INDIVIDUAL_MELTERS_MARK;
            case ASSAYERS_MARK -> MarkType.ASSAYERS_MARK;
            case COLLECTIVE_RESPONSIBILITY_MARK -> MarkType.COLLECTIVE_RESPONSIBILITY_MARK;
            case MELTERS_LICENCE -> LicenceType.MELTERS_LICENCE;
            case INDIVIDUAL_MELTERS_LICENCE -> LicenceType.INDIVIDUAL_MELTERS_LICENCE;
            case ASSAYER_LICENCE -> LicenceType.ASSAYER_LICENCE;
            case PURCHASE_LICENCE -> LicenceType.PURCHASE_LICENCE;
            case PURCHASE_REGISTRATION -> LicenceType.PURCHASE_REGISTRATION;
            case ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING -> LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING;
            case AGREEMENT_TYPE_ONE -> AgreementType.AGREEMENT_TYPE_ONE;
            case AGREEMENT_TYPE_TWO -> AgreementType.AGREEMENT_TYPE_TWO;
        };
    }
}

