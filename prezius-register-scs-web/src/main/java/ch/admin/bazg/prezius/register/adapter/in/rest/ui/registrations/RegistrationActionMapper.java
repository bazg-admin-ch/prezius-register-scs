package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.RegistrationActionDto;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
interface RegistrationActionMapper {
    RegistrationActionDto toDto(RegistrationAction action);

    List<RegistrationActionDto> toDtos(List<RegistrationAction> actions);
}
