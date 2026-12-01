package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessDueRegistrationSurveillancesUseCase;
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
@Tag(name = "Process due registration surveillances")
class ProcessDueRegistrationSurveillancesDevopsRestController {

    private final ProcessDueRegistrationSurveillancesUseCase processDueRegistrationSurveillancesUseCase;

    @Operation(
            summary = "Trigger processing of due registration surveillances",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Successfully triggered due registration surveillance processing")
            }
    )
    @PostMapping(value = "process-due-registration-surveillances")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('errorhandling', 'retry')")
    public void processDueRegistrationSurveillances() {
        processDueRegistrationSurveillancesUseCase.process();
    }
}
