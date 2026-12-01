package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.RepublishRegistrationUpdatedEventsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/devops-api/")
@Tag(name = "Republish updated events")
class RepublishUpdatedEventsRestController {

    private final RepublishRegistrationUpdatedEventsUseCase republishRegistrationUpdatedEventsUseCase;

    @Operation(
            summary = "Republish updated events and regenerate PDF documents for selected registrations. If registrationIdFilter (request body) is not set, process all registrations",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Successfully regenerated PDF documents and sent updated events")
            }
    )
    @PostMapping(value = "republish-updated-events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('errorhandling', 'retry')")
    public void republishUpdatedEvents(@RequestBody(required = false) final List<UUID> registrationIdFilter) {
        republishRegistrationUpdatedEventsUseCase.process(registrationIdFilter);
    }
}
