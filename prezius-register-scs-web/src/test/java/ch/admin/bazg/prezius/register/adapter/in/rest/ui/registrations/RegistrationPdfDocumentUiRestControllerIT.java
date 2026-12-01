package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.RegenerateRegistrationPdfDocumentUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
class RegistrationPdfDocumentUiRestControllerIT extends ITBase {

    private static final String URL = "/ui-api/registrations/%s/pdf-documents";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RegenerateRegistrationPdfDocumentUseCase regenerateRegistrationPdfDocumentUseCase;

    @Test
    void whenRegeneratePdfDocument_thenReturnOkAndDelegateToUseCase() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        final var role = SemanticApplicationRole.builder().system("prezius").resource("registration").operation("whatever").build();
        final var authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();

        mockMvc.perform(post(URL.formatted(registrationId)).with(authentication(authentication)).with(csrf()))
                .andExpect(status().isOk());

        verify(regenerateRegistrationPdfDocumentUseCase).process(registrationId);
    }

    @Test
    void whenNoToken_thenReturnUnauthenticated() throws Exception {
        final UUID registrationId = UUID.randomUUID();

        mockMvc.perform(post(URL.formatted(registrationId)).with(csrf()))
               .andExpect(status().isUnauthorized());
    }
}
