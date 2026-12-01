package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markimage;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkImageQuery;
import ch.admin.bazg.prezius.register.publicapi.api.MarkImagesApi;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class GetMarkImagePublicRestController implements MarkImagesApi {

    private final GetMarkImageQuery getMarkImageQuery;

    @Override
    public ResponseEntity<Resource> getMarkImage(final String markType, final Long sequenceNumber) {
        final var imageFile = getMarkImageQuery.getImage(MarkType.valueOf(markType), sequenceNumber);
        return ResponseEntity.ok()
                             .contentType(MediaType.parseMediaType(imageFile.contentType()))
                             .body(new ByteArrayResource(imageFile.content()));
    }
}
