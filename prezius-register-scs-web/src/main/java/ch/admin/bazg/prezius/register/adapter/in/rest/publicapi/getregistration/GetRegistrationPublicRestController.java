package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.getregistration;

import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.publicapi.api.GetRegistrationPublicApiApi;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationPublicResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class GetRegistrationPublicRestController implements GetRegistrationPublicApiApi {

    private final GetRegistrationQuery getRegistrationQuery;
    private final GetRegistrationQueryResponseMapper responseMapper;

    @Override
    @PreAuthorize("hasRoleForAllPartners('', 'registration', 'read')")
    public ResponseEntity<GetRegistrationPublicResponseDto> getRegistrationById(final UUID registrationId) {
        final var output = getRegistrationQuery.get(registrationId);
        return ResponseEntity.ok(responseMapper.toResponseDto(output));
    }
}
