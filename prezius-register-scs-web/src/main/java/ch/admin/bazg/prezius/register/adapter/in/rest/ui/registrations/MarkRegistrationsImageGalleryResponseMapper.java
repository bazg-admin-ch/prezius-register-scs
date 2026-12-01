package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.GetMarkImageGalleryResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.MarkImageDto;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchMarkRegistrationImagesUseCase;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface MarkRegistrationsImageGalleryResponseMapper {

    GetMarkImageGalleryResponseDto toImageGalleryDto(SearchMarkRegistrationImagesUseCase.Output output);

    MarkImageDto toMarkImageDto(SearchMarkRegistrationImagesUseCase.Output.MarkImage markImage);
}
