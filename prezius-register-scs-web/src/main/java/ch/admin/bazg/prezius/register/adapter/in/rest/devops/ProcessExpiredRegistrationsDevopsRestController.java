package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessExpiredRegistrationsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/devops-api/")
@Tag(name = "Process expired registrations")
class ProcessExpiredRegistrationsDevopsRestController {

    private final ProcessExpiredRegistrationsUseCase processExpiredRegistrationsUseCase;

    @Operation(
            summary = "Trigger processing of expired registrations",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Successfully triggered expired registration processing")
            }
    )
    @PostMapping(value = "process-expired-registrations")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('errorhandling', 'retry')")
    public void processExpiredRegistrations() {
        processExpiredRegistrationsUseCase.process();
    }
}
