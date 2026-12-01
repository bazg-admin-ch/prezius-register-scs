package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.SendInitialRegistrationCreatedEventsUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class SendInitialRegistrationCreatedEventsRestAdapteIT extends ITBase {
    private static final String URL = "/devops-api/send-registration-created-events";

    private static final SemanticApplicationRole PREZIUS_ERRORHANDLING_RETRY = SemanticApplicationRole
            .builder()
            .system("prezius")
            .resource("errorhandling")
            .operation("retry")
            .build();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SendInitialRegistrationCreatedEventsUseCase sendInitialRegistrationCreatedEventsUseCase;

    @Test
    void whenUserHasRequiredRoles_thenReturnNoContent() throws Exception {
        // Given
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_ERRORHANDLING_RETRY).build();
        final String requestBody = """
                {
                    "fromYearInclusive": 2023,
                    "toYearExclusive": 2025
                }
                """;

        // When
        mockMvc.perform(post(URL).with(authentication(authentication)).contentType(MediaType.APPLICATION_JSON).content(requestBody))
               .andExpect(status().isNoContent());

        // Then
        verify(sendInitialRegistrationCreatedEventsUseCase).sendEvents(2023, 2025);
    }

    @Test
    void whenUserLacksRequiredRoles_thenReturnForbidden() throws Exception {
        // Given
        final SemanticApplicationRole errorHandlingRole = SemanticApplicationRole
                .builder()
                .system("prezius")
                .resource("errorhandling")
                .operation("other")
                .build();
        final String requestBody = """
                {
                    "fromYearInclusive": 2023,
                    "toYearExclusive": 2025
                }
                """;
        final JeapAuthenticationToken authenticationWrongRole = JeapAuthenticationTestTokenBuilder.create().withUserRoles(errorHandlingRole).build();

        // When
        mockMvc.perform(post(URL).with(authentication(authenticationWrongRole)).contentType(MediaType.APPLICATION_JSON).content(requestBody))
               .andExpect(status().isForbidden());

        // Then
        verifyNoInteractions(sendInitialRegistrationCreatedEventsUseCase);
    }

}