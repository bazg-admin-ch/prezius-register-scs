package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markframes;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.publicapi.api.MarkFramesApi;
import ch.admin.bazg.prezius.register.publicapi.model.TranslatedItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
class GetMarkFramesPublicRestController implements MarkFramesApi {

    /* Port can only be used here, because we directly get the MarkFrames from the DB without any other logic. As soon as we need any additional logic here, we have to create a In-Port (Query) */
    private final GetMarkFramesPort getMarkFramesPort;
    private final MarkFramePublicResponseMapper markFramePublicResponseMapper;

    @Override
    @PreAuthorize("hasRoleForAllPartners('', 'registration', 'read')")
    public ResponseEntity<List<TranslatedItemDto>> getMarkFrames() {
        return ResponseEntity.ok(markFramePublicResponseMapper.toDtoList(getMarkFramesPort.getAll()));
    }
}
