package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrationcomments;

import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationCommentsQuery;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationCommentUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationCommentGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class RegistrationCommentUiRestControllerIT extends ITBase {

    private static final String BASE_URL = "/ui-api/registrations/%s/comments";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateRegistrationCommentUseCase createRegistrationCommentUseCase;
    @MockitoBean
    private GetRegistrationCommentsQuery getRegistrationCommentsQuery;

    @Test
    void givenValidRequest_whenCreateRegistrationComment_thenReturnsCreatedAndDelegatesToUseCase() {
        final UUID registrationId = UUID.randomUUID();
        final String comment = "Comment from UI";
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("marklicence-registration")
                .operation("update")
                .build();
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();

        assertDoesNotThrow(() -> {
            mockMvc.perform(post(BASE_URL.formatted(registrationId))
                            .with(authentication(authentication))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"comment\":\"%s\"}".formatted(comment)))
                   .andExpect(status().isCreated());
        });
        verify(createRegistrationCommentUseCase).createComment(registrationId, comment);
    }

    @Test
    void givenValidRequestWithNoAuth_whenCreateRegistrationComment_thenReturnForbidden() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        final String comment = "Comment from UI";
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("registration")
                .operation("read")
                .build();
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();

        mockMvc.perform(post(BASE_URL.formatted(registrationId))
                        .with(authentication(authentication))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"comment\":\"%s\"}".formatted(comment)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(createRegistrationCommentUseCase);
    }

    @Test
    void givenRegistrationComments_whenGetRegistrationComments_thenResponseContainsMappedComments() {
        final UUID registrationId = UUID.randomUUID();
        final var registration = RegistrationGenerator.generateAsMark();
        final var firstComment = RegistrationCommentGenerator.generate(registration);
        final var secondComment = RegistrationCommentGenerator.generate(registration);
        when(getRegistrationCommentsQuery.getCommentsByRegistrationId(registrationId)).thenReturn(List.of(firstComment, secondComment));
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("marklicence-registration")
                .operation("read")
                .build();
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();

        assertDoesNotThrow(() -> {
            mockMvc.perform(get(BASE_URL.formatted(registrationId))
                            .with(authentication(authentication)))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                                                     [
                                                        {
                                                            "id":"%s",
                                                            "comment":"Comment",
                                                            "commentBy":
                                                            {
                                                                "fullName":"John Doe",
                                                                "preferredUsername":"JD"
                                                            },
                                                            "createdAt":"%s"
                                                        },
                                                        {
                                                            "id":"%s",
                                                            "comment":"Comment",
                                                            "commentBy":
                                                            {
                                                                "fullName":"John Doe",
                                                                "preferredUsername":"JD"
                                                            },
                                                            "createdAt":"%s"
                                                        }
                                                     ]
                                                     """.formatted(
                                                            firstComment.getId().toString(),
                                                            firstComment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                                                            secondComment.getId().toString(),
                            secondComment.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                    )));
        });

        verify(getRegistrationCommentsQuery).getCommentsByRegistrationId(registrationId);
    }

    @Test
    void givenRegistrationComments_whenGetRegistrationComments_thenReturnForbidden() throws Exception {
        final UUID registrationId = UUID.randomUUID();
        final var registration = RegistrationGenerator.generateAsMark();
        final var firstComment = RegistrationCommentGenerator.generate(registration);
        final var secondComment = RegistrationCommentGenerator.generate(registration);
        when(getRegistrationCommentsQuery.getCommentsByRegistrationId(registrationId)).thenReturn(List.of(firstComment, secondComment));
        final var role = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("registration")
                .operation("update")
                .build();
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create().withUserRoles(role).build();

        mockMvc.perform(get(BASE_URL.formatted(registrationId))
                        .with(authentication(authentication)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(getRegistrationCommentsQuery);
    }
}
