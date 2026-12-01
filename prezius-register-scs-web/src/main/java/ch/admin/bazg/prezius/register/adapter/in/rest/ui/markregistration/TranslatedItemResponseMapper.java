package ch.admin.bazg.prezius.register.adapter.in.rest.ui.markregistration;

import ch.admin.bazg.prezius.register.api.ui.model.TranslatedItemDto;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface TranslatedItemResponseMapper {

    List<TranslatedItemDto> toDtoListFromMarkDescriptors(List<MarkDescriptor> markDescriptors);

    @Mapping(target = "de", source = "translatedDescription.descriptionDe")
    @Mapping(target = "en", source = "translatedDescription.descriptionEn")
    @Mapping(target = "fr", source = "translatedDescription.descriptionFr")
    @Mapping(target = "it", source = "translatedDescription.descriptionIt")
    TranslatedItemDto toDto(MarkFrame markFrame);

    List<TranslatedItemDto> toDtoListFromMarkFrames(List<MarkFrame> markFrames);

    @Mapping(target = "de", source = "translatedDescription.descriptionDe")
    @Mapping(target = "en", source = "translatedDescription.descriptionEn")
    @Mapping(target = "fr", source = "translatedDescription.descriptionFr")
    @Mapping(target = "it", source = "translatedDescription.descriptionIt")
    TranslatedItemDto toDto(MarkDescriptor markDescriptor);

}
