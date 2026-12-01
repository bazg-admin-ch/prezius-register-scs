package ch.admin.bazg.prezius.register.domain.legacy;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.domain.exception.LicenceTypeDoesNotExistInLegacyDataException;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;

@Mapper(componentModel = "spring")
public interface BewilligungTypMapper {

    default LicenceType toLicenceType(final int type) {
        return toLicenceType(String.valueOf(type));
    }

    @ValueMapping(source = "2", target = "ASSAYER_LICENCE")
    @ValueMapping(source = "3", target = "MELTERS_LICENCE")
    @ValueMapping(source = "5", target = "PURCHASE_REGISTRATION")
    @ValueMapping(source = "6", target = "PURCHASE_LICENCE")
    @ValueMapping(source = "7", target = "ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING")
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.THROW_EXCEPTION)
    LicenceType toLicenceType(final String typ);

    /**
     * Maps LicenceType to legacy typ value
     *
     * @param licenceType the LicenceType value
     *
     * @return the corresponding typ value for the legacy system
     */
    default int toBewilligungTyp(final LicenceType licenceType) {
        return switch (licenceType) {
            case ASSAYER_LICENCE -> 2;
            case MELTERS_LICENCE -> 3;
            case PURCHASE_REGISTRATION -> 5;
            case PURCHASE_LICENCE -> 6;
            case ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING -> 7;
            default -> throw new LicenceTypeDoesNotExistInLegacyDataException(licenceType);
        };
    }

}
