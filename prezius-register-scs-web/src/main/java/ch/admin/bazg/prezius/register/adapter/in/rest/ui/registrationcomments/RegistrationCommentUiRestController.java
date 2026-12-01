package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrationcomments;

import ch.admin.bazg.prezius.register.api.ui.api.RegistrationCommentApi;
import ch.admin.bazg.prezius.register.api.ui.model.CreateRegistrationCommentRequest;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationCommentDto;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationCommentsQuery;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationCommentUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
class RegistrationCommentUiRestController implements RegistrationCommentApi {

    private final CreateRegistrationCommentUseCase createRegistrationCommentUseCase;
    private final GetRegistrationCommentsQuery getRegistrationCommentsQuery;
    private final RegistrationCommentResponseMapper registrationCommentResponseMapper;

    @Override
    @PreAuthorize("hasRoleForAllPartners('marklicence-registration', 'update')")
    public ResponseEntity<Void> createRegistrationComment(final UUID registrationId, final CreateRegistrationCommentRequest createRegistrationCommentRequest) {
        createRegistrationCommentUseCase.createComment(registrationId, createRegistrationCommentRequest.getComment());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    @PreAuthorize("hasRoleForAllPartners('marklicence-registration', 'read')")
    public ResponseEntity<List<RegistrationCommentDto>> getRegistrationComments(final UUID registrationId) {
        final var comments = getRegistrationCommentsQuery.getCommentsByRegistrationId(registrationId);
        return ResponseEntity.ok(registrationCommentResponseMapper.toDtoList(comments));
    }
}
