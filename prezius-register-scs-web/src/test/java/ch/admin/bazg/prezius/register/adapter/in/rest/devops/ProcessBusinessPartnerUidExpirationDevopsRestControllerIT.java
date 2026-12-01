package ch.admin.bazg.prezius.register.adapter.in.rest.devops;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessBusinessPartnerUidExpirationUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ProcessBusinessPartnerUidExpirationDevopsRestControllerIT extends ITBase {

    private static final String URL = "/devops-api/process-business-partner-uid-expiration";

    private static final SemanticApplicationRole PREZIUS_ERRORHANDLING_RETRY = SemanticApplicationRole
            .builder()
            .system("prezius")
            .resource("errorhandling")
            .operation("retry")
            .build();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProcessBusinessPartnerUidExpirationUseCase processBusinessPartnerUidExpirationUseCase;

    @Test
    void whenUserHasRequiredRoles_thenReturnNoContent() throws Exception {
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(PREZIUS_ERRORHANDLING_RETRY).build();

        mockMvc.perform(post(URL).with(authentication(authentication)))
               .andExpect(status().isNoContent());

        verify(processBusinessPartnerUidExpirationUseCase).process();
    }

    @Test
    void whenUserLacksRequiredRoles_thenReturnForbidden() throws Exception {
        final SemanticApplicationRole wrongRole = SemanticApplicationRole
                .builder()
                .system("prezius")
                .resource("errorhandling")
                .operation("other")
                .build();
        final JeapAuthenticationToken authenticationWrongRole = JeapAuthenticationTestTokenBuilder.create().withUserRoles(wrongRole).build();

        mockMvc.perform(post(URL).with(authentication(authenticationWrongRole)))
               .andExpect(status().isForbidden());

        verifyNoInteractions(processBusinessPartnerUidExpirationUseCase);
    }
}
