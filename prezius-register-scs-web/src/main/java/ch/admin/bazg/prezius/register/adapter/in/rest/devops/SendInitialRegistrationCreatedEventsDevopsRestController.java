package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.SendInitialRegistrationCreatedEventsUseCase;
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

@RestController
@RequiredArgsConstructor
@RequestMapping("/devops-api/")
@Tag(name = "Synchronize legacy data")
class SendInitialRegistrationCreatedEventsDevopsRestController {

    private final SendInitialRegistrationCreatedEventsUseCase sendInitialRegistrationCreatedEventsUseCase;

    @Operation(
            summary = "Send PreziusRegistrationCreatedEvent for all existing registrations.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Successfully sent events")
            }
    )
    @PostMapping(value = "send-registration-created-events")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('errorhandling', 'retry')")
    public void synchronizeLegacyData(@RequestBody final RequestDto requestDto) {
        sendInitialRegistrationCreatedEventsUseCase.sendEvents(requestDto.fromYearInclusive(), requestDto.toYearExclusive);
    }

    record RequestDto(int fromYearInclusive, int toYearExclusive) {

    }
}
