package ch.admin.bazg.prezius.register.domain.legacy;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ShabPublArtMapper {

    /**
     * Maps legacy publ art to change type
     * 
     * @param publArt The publ art value from the legacy system
     * @return the corresponding RegistrationChangeType
     */
    default RegistrationChangeType toRegistrationChangeType(final String publArt) {
        return switch (publArt) {
            case "1" -> RegistrationChangeType.REGISTRATION;
            case "2" -> RegistrationChangeType.RENEWAL;
            case "3" -> RegistrationChangeType.DELETION;
            case "5" -> RegistrationChangeType.TRANSFER_OF_MARK;
            default -> throw new IllegalArgumentException("Unknown publArt value: " + publArt);
        };
    }
}
