package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.searchunmatchedlegacyowners;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchUnmatchedLegacyOwnersUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class SearchUnmatchedLegacyOwnersPublicRestControllerIT extends ITBase {

    private static final String BUSINESS_PARTNER = "10000012345";

    private final MockMvc mockMvc;

    @MockitoBean
    private SearchUnmatchedLegacyOwnersUseCase searchUnmatchedLegacyOwnersUseCase;

    @Test
    void whenValidAuthentication_thenReturnResults() {
        mockUseCase();
        final var authentication = validAuthentication();

        assertDoesNotThrow(() -> {
            performRestCall(authentication)
                    .andExpect(status().isOk())
                    .andReturn().getResponse();
        });

        verify(searchUnmatchedLegacyOwnersUseCase).search(any());
    }

    @Test
    void whenInvalidAuthentication_thenReturnResults() {
        final var authentication = invalidAuthentication();

        assertDoesNotThrow(() -> {
            performRestCall(authentication)
                    .andExpect(status().isForbidden())
                    .andReturn().getResponse();
        });

        verify(searchUnmatchedLegacyOwnersUseCase, never()).search(any());
    }

    @Test
    void whenCalled_thenUseCaseIsCalledWithRightParameters() {
        mockUseCase();
        final var authentication = validAuthentication();

        assertDoesNotThrow(() -> {
            performRestCall(authentication)
                    .andExpect(status().isOk())
                    .andReturn().getResponse();
        });

        verify(searchUnmatchedLegacyOwnersUseCase).search(SearchUnmatchedLegacyOwnersUseCase.Input.builder()
                                                                                                  .name("A name")
                                                                                                  .addressStreet("A street")
                                                                                                  .city("A city")
                                                                                                  .country("A country")
                                                                                                  .number("A number")
                                                                                                  .pageIndex(3)
                                                                                                  .pageSize(5)
                                                                                                  .build());
    }

    private void mockUseCase() {
        when(searchUnmatchedLegacyOwnersUseCase.search(any())).thenReturn(Page.empty());
    }

    private JeapAuthenticationToken validAuthentication() {
        final var role = SemanticApplicationRole.builder().system("prezius").resource("registration").operation("read").build();
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();
    }

    private JeapAuthenticationToken invalidAuthentication() {
        final var role = SemanticApplicationRole.builder().system("prezius").resource("registration").operation("write").build();
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();
    }

    private ResultActions performRestCall(final JeapAuthenticationToken authenticationToken) throws Exception {
        return mockMvc.perform(get("/public-api/legacy-owners/unmatched").with(authentication(authenticationToken))
                                                                         .param("name", "A name")
                                                                         .param("addressStreet", "A street")
                                                                         .param("city", "A city")
                                                                         .param("country", "A country")
                                                                         .param("number", "A number")
                                                                         .param("pageIndex", "3")
                                                                         .param("pageSize", "5"));
    }
}
