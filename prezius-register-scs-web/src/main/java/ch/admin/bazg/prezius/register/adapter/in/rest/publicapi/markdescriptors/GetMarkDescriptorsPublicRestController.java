package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markdescriptors;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.publicapi.api.MarkDescriptorsApi;
import ch.admin.bazg.prezius.register.publicapi.model.TranslatedItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
class GetMarkDescriptorsPublicRestController implements MarkDescriptorsApi {

    private final GetMarkDescriptorPort getMarkDescriptorPort;
    private final MarkDescriptorPublicResponseMapper markDescriptorPublicResponseMapper;

    @Override
    @PreAuthorize("hasRoleForAllPartners('', 'registration', 'read')")
    public ResponseEntity<List<TranslatedItemDto>> getMarkDescriptors() {
        return ResponseEntity.ok(markDescriptorPublicResponseMapper.toDtoList(getMarkDescriptorPort.getAll()));
    }
}
