package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrationcomments;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationCommentDto;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationCommentDtoCommentBy;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
interface RegistrationCommentResponseMapper {

    @Mapping(source = "createdBy", target = "commentBy", qualifiedByName = "toCommentBy")
    RegistrationCommentDto toDto(RegistrationComment registrationComment);

    @Named("toCommentBy")
    RegistrationCommentDtoCommentBy toCommentBy(UserAuditMetadata userAuditMetadata);

    List<RegistrationCommentDto> toDtoList(List<RegistrationComment> comments);
}
