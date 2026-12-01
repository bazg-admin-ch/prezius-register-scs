package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.RepublishRegistrationUpdatedEventsUseCase;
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

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RepublishUpdatedEventsRestControllerIT extends ITBase {

    private static final String URL = "/devops-api/republish-updated-events";

    private static final SemanticApplicationRole PREZIUS_ERRORHANDLING_RETRY = SemanticApplicationRole
            .builder()
            .system("prezius")
            .resource("errorhandling")
            .operation("retry")
            .build();

    private final MockMvc mockMvc;

    @MockitoBean
    private RepublishRegistrationUpdatedEventsUseCase republishRegistrationUpdatedEventsUseCase;

    @Test
    void whenUserHasRequiredRoles_thenCallUseCaseAndReturnNoContent() throws Exception {
        // Given
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_ERRORHANDLING_RETRY).build();

        // When
        mockMvc.perform(post(URL).with(authentication(authentication)))
                .andExpect(status().isNoContent());

        // Then
        verify(republishRegistrationUpdatedEventsUseCase).process(null);
    }

    @Test
    void whenRegistrationIdsFilterSet_thenCallUseCaseWithRegistrationIds() throws Exception {
        // Given
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_ERRORHANDLING_RETRY).build();

        // When
        mockMvc.perform(post(URL)
                        .with(authentication(authentication))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content("""
                                [
                                "60e7cf84-7f70-4338-b6a8-f5d340285e12",
                                "faf09c46-6d53-4776-a600-aada45bb2ffd",
                                "37477079-17a5-42ac-ad76-2713da275e23"
                                ]
                                """)

                )
                .andExpect(status().isNoContent());

        // Then
        verify(republishRegistrationUpdatedEventsUseCase).process(
                List.of(
                        UUID.fromString("60e7cf84-7f70-4338-b6a8-f5d340285e12"),
                        UUID.fromString("faf09c46-6d53-4776-a600-aada45bb2ffd"),
                        UUID.fromString("37477079-17a5-42ac-ad76-2713da275e23")
                ));
    }

    @Test
    void whenUserLacksRequiredRoles_thenReturnForbidden() throws Exception {
        // Given
        final SemanticApplicationRole otherRole = SemanticApplicationRole
                .builder()
                .system("prezius")
                .resource("errorhandling")
                .operation("whatever")
                .build();
        final JeapAuthenticationToken authenticationWrongRole = JeapAuthenticationTestTokenBuilder.create().withUserRoles(otherRole).build();

        // When
        mockMvc.perform(post(URL).with(authentication(authenticationWrongRole)))
                .andExpect(status().isForbidden());

        // Then
        verifyNoInteractions(republishRegistrationUpdatedEventsUseCase);
    }

}