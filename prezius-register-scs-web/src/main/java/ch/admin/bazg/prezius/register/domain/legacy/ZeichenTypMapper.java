package ch.admin.bazg.prezius.register.domain.legacy;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ZeichenTypMapper {

    /**
     * Maps legacy typ and km values to MarkType
     * 
     * @param typ The type value from the legacy system
     * @param km The km value indicating if it's a collective mark
     * @return the corresponding MarkType
     */
    default MarkType toMarkType(final int typ, final boolean km) {
        return switch (typ) {
            case 1 -> km ? MarkType.COLLECTIVE_RESPONSIBILITY_MARK : MarkType.RESPONSIBILITY_MARK;
            case 2 -> MarkType.INDIVIDUAL_MELTERS_MARK;
            case 3 -> MarkType.ASSAYERS_MARK;
            case 4 -> MarkType.MELTERS_MARK;
            default -> throw new IllegalArgumentException("Unknown typ value: " + typ);
        };


    }

    /**
     * Maps MarkType to legacy typ value
     * 
     * @param markType the MarkType value
     * @return the corresponding typ value for the legacy system
     */
    default int toZeichenTyp(final MarkType markType) {
        return switch (markType) {
            case COLLECTIVE_RESPONSIBILITY_MARK, RESPONSIBILITY_MARK -> 1;
            case INDIVIDUAL_MELTERS_MARK -> 2;
            case ASSAYERS_MARK -> 3;
            case MELTERS_MARK -> 4;
        };
    }

}
