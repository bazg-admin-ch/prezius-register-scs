package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.DeleteRegistrationsUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.exception.LastActiveMarkOfTypeCannotBeDeletedException;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.togglz.core.context.FeatureContext;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class RegistrationUiRestControllerDeleteIT extends ITBase {

    private static final String BASE_URL = "/ui-api/registrations/%s";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeleteRegistrationsUseCase deleteRegistrationsUseCase;

    @Test
    void givenValidRequest_whenDeleteRegistration_thenReturnsNoContentAndDelegatesToUseCase() throws Exception {
        final UUID registrationId = UUID.randomUUID();

        mockMvc.perform(delete(BASE_URL.formatted(registrationId))
                        .with(authentication(updateRoleAuthentication())))
                .andExpect(status().isNoContent());

        verify(deleteRegistrationsUseCase).delete(registrationId, RegistrationChangeTrigger.EMPLOYEE_ACTION);
    }

    @Test
    void givenRequestWithoutRequiredRole_whenDeleteRegistration_thenReturnsForbidden() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("marklicence-registration")
                .operation("read")
                .build();
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();

        mockMvc.perform(delete(BASE_URL.formatted(registrationId))
                        .with(authentication(authentication)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(deleteRegistrationsUseCase);
    }

    @Test
    void givenUnknownRegistration_whenDeleteRegistration_thenReturnsNotFound() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        doThrow(new RegistrationNotFoundException(registrationId))
                .when(deleteRegistrationsUseCase).delete(eq(registrationId), eq(RegistrationChangeTrigger.EMPLOYEE_ACTION));

        mockMvc.perform(delete(BASE_URL.formatted(registrationId))
                        .with(authentication(updateRoleAuthentication())))
                .andExpect(status().isNotFound());
    }

    @Test
    void givenLastActiveMarkOfType_whenDeleteRegistration_thenReturnsConflict() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        doThrow(new LastActiveMarkOfTypeCannotBeDeletedException(registrationId, MarkType.MELTERS_MARK))
                .when(deleteRegistrationsUseCase).delete(eq(registrationId), eq(RegistrationChangeTrigger.EMPLOYEE_ACTION));

        mockMvc.perform(delete(BASE_URL.formatted(registrationId))
                        .with(authentication(updateRoleAuthentication())))
                .andExpect(status().isConflict());
    }

    @Nested
    class WhenFeatureFlagPrezius3_0Disabled {

        @Test
        void thenReturnsNotFoundAndSkipsUseCase() throws Exception {
            final UUID registrationId = UUID.randomUUID();
            FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);

            try {
                mockMvc.perform(delete(BASE_URL.formatted(registrationId))
                                .with(authentication(updateRoleAuthentication())))
                        .andExpect(status().isNotFound());

                verifyNoInteractions(deleteRegistrationsUseCase);
            } finally {
                FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
            }
        }
    }

    private JeapAuthenticationToken updateRoleAuthentication() {
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("marklicence-registration")
                .operation("update")
                .build();
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();
    }
}
