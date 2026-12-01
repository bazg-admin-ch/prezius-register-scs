package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.markdescriptors;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorToMarkRegistrationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetMarkDescriptorsPublicRestControllerIT extends ITBase {

    private static final String API_URL = "/public-api/mark-descriptors";
    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("registration")
                                                                                            .operation("read")
                                                                                            .build();

    private final MockMvc mockMvc;

    @MockitoBean
    private GetMarkDescriptorPort getMarkDescriptorPort;

    @MockitoBean
    private StoreMarkDescriptorPort storeMarkDescriptorPort;

    @MockitoBean
    private StoreMarkDescriptorToMarkRegistrationPort storeMarkDescriptorToMarkRegistrationPort;

    @Test
    void givenValidRole_whenCalled_thenReturnList() {
        final String expectedResponseBody = """
                [
                  {
                    "id": "1d469f8f-8063-4603-b46d-7a90dc5f673c",
                    "de": "de123",
                    "en": "en456",
                    "fr": "fr789",
                    "it": "it012"
                  }
                ]
                """;
        final MarkDescriptor markDescriptor = MarkDescriptorGenerator.generate(
                b -> b
                        .id(UUID.fromString("1d469f8f-8063-4603-b46d-7a90dc5f673c"))
                        .translatedDescription(TranslatedDescription.builder()
                                                                    .descriptionDe("de123")
                                                                    .descriptionEn("en456")
                                                                    .descriptionFr("fr789")
                                                                    .descriptionIt("it012")
                                                                    .build()));
        when(getMarkDescriptorPort.getAll()).thenReturn(List.of(markDescriptor));
        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(PREZIUS_READ_ROLE);

        assertDoesNotThrow(() -> mockMvc.perform(get(API_URL).with(authentication(authentication)))
                                        .andExpect(status().isOk())
                                        .andExpect(content().json(expectedResponseBody)));
    }

    @Test
    void givenInvalidRole_whenCalled_thenReturnForbidden() {
        final var testRole = SemanticApplicationRole.builder()
                                                    .system("prezius")
                                                    .resource("registration")
                                                    .operation("test")
                                                    .build();
        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(testRole);

        assertDoesNotThrow(() -> mockMvc.perform(get(API_URL).with(authentication(authentication)))
                                        .andExpect(status().isForbidden()));
    }

    @Test
    void givenBusinessPartnerRole_whenCalled_thenReturnForbidden() {
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create()
                                                                                         .withBusinessPartnerRoles("1000131417", PREZIUS_READ_ROLE)
                                                                                         .build();

        assertDoesNotThrow(() -> mockMvc.perform(get(API_URL).with(authentication(authentication)))
                                        .andExpect(status().isForbidden()));
    }

    private JeapAuthenticationToken createAuthenticationForUserRoles(final SemanticApplicationRole... userRoles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userRoles).build();
    }
}
