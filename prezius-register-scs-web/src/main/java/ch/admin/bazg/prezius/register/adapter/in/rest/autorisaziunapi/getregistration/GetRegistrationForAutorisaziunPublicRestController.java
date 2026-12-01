package ch.admin.bazg.prezius.register.adapter.in.rest.autorisaziunapi.getregistration;

import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.publicapi.api.GetRegistrationForAutorisaziunPublicApiApi;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationForAutorisaziunPublicResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
class GetRegistrationForAutorisaziunPublicRestController implements GetRegistrationForAutorisaziunPublicApiApi {

    private final GetRegistrationQuery getRegistrationQuery;
    private final GetRegistrationForAutorisaziunQueryResponseMapper responseMapper;

    @Override
    @PreAuthorize("hasRoleForAllPartners('', 'registration', 'read')")
    public ResponseEntity<GetRegistrationForAutorisaziunPublicResponseDto> getRegistrationByIdForAutorisaziun(final UUID registrationId) {
        final var output = getRegistrationQuery.get(registrationId);
        return ResponseEntity.ok(responseMapper.toResponseDto(output));
    }
}
