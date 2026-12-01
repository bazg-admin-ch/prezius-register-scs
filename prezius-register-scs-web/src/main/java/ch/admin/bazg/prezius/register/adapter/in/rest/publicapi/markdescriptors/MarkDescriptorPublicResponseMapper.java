package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markdescriptors;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.publicapi.model.TranslatedItemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
interface MarkDescriptorPublicResponseMapper {

    @Mapping(target = "de", source = "translatedDescription.descriptionDe")
    @Mapping(target = "en", source = "translatedDescription.descriptionEn")
    @Mapping(target = "fr", source = "translatedDescription.descriptionFr")
    @Mapping(target = "it", source = "translatedDescription.descriptionIt")
    TranslatedItemDto toDto(MarkDescriptor markDescriptor);

    List<TranslatedItemDto> toDtoList(List<MarkDescriptor> markDescriptors);
}
