package ch.admin.bazg.prezius.register.adapter.in.rest.ui.markregistration;

import ch.admin.bazg.prezius.common.exceptions.PreziusValidationException;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.UpdateMarkAttributesUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.togglz.core.context.FeatureContext;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class MarkAttributesUiRestControllerIT extends ITBase {

    private static final String URL = "/ui-api/mark-registrations/%s/attributes";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateMarkAttributesUseCase updateMarkAttributesUseCase;

    @Test
    void updateMarkRegistrationAttributes_whenRequestIsValid_thenReturnsNoContent() throws Exception {
        final UUID registrationId = UUID.randomUUID();

        mockMvc.perform(put(URL.formatted(registrationId))
                        .with(authentication(updateRoleAuthentication()))
                        .contentType("application/json")
                        .content("""
                                {
                                  "charactersCombination": "ABC",
                                  "numbersCombination": "123",
                                  "markFrameIds": [],
                                  "markDescriptorIds": []
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(updateMarkAttributesUseCase).update(any());
    }

    @Test
    void updateMarkRegistrationAttributes_whenUpdateRoleIsMissing_thenReturnsForbidden() throws Exception {
        mockMvc.perform(put(URL.formatted(UUID.randomUUID()))
                        .with(authentication(JeapAuthenticationTestTokenBuilder.create().build()))
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(updateMarkAttributesUseCase);
    }

    @Test
    void updateMarkRegistrationAttributes_whenRegistrationIsUnknown_thenReturnsNotFound() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        doThrow(new RegistrationNotFoundException(registrationId))
                .when(updateMarkAttributesUseCase).update(any());

        mockMvc.perform(put(URL.formatted(registrationId))
                        .with(authentication(updateRoleAuthentication()))
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateMarkRegistrationAttributes_whenAttributeIdIsUnknown_thenReturnsBadRequest() throws Exception {
        doThrow(new PreziusValidationException("Mark frame not found"))
                .when(updateMarkAttributesUseCase).update(any());

        mockMvc.perform(put(URL.formatted(UUID.randomUUID()))
                        .with(authentication(updateRoleAuthentication()))
                        .contentType("application/json")
                        .content("{\"markFrameIds\":[\"00000000-0000-0000-0000-000000000001\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMarkRegistrationAttributes_whenFrameIdIsNull_thenReturnsBadRequest() throws Exception {
        mockMvc.perform(put(URL.formatted(UUID.randomUUID()))
                        .with(authentication(updateRoleAuthentication()))
                        .contentType("application/json")
                        .content("{\"markFrameIds\":[null]}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(updateMarkAttributesUseCase);
    }

    @Test
    void updateMarkRegistrationAttributes_whenDescriptorIdIsNull_thenReturnsBadRequest() throws Exception {
        mockMvc.perform(put(URL.formatted(UUID.randomUUID()))
                        .with(authentication(updateRoleAuthentication()))
                        .contentType("application/json")
                        .content("{\"markDescriptorIds\":[null]}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(updateMarkAttributesUseCase);
    }

    @Test
    void updateMarkRegistrationAttributes_whenFeatureFlagIsDisabled_thenReturnsNotFound() throws Exception {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);

        try {
            mockMvc.perform(put(URL.formatted(UUID.randomUUID()))
                            .with(authentication(updateRoleAuthentication()))
                            .contentType("application/json")
                            .content("{}"))
                    .andExpect(status().isNotFound());

            verifyNoInteractions(updateMarkAttributesUseCase);
        } finally {
            FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        }
    }

    private ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken updateRoleAuthentication() {
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("marklicence-registration")
                .operation("update")
                .build();
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();
    }
}
