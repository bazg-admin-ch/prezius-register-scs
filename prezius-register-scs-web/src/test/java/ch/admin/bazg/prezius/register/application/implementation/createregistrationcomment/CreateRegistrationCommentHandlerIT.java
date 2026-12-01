package ch.admin.bazg.prezius.register.application.implementation.createregistrationcomment;

import ch.admin.bazg.prezius.common.audit.JeapAuthenticationAuditorAware;
import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetExpiringRegistrationsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationCommentsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.SearchRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class CreateRegistrationCommentHandlerIT extends ITBase {

    private final CreateRegistrationCommentHandler handlerUnderTest;

    @Autowired
    private GetRegistrationPort getRegistrationPort;
    @Autowired
    private StoreRegistrationPort storeRegistrationPort;
    @Autowired
    private GetExpiringRegistrationsPort getExpiringRegistrationsPort;
    @Autowired
    private SearchRegistrationPort searchRegistrationPort;
    @Autowired
    private GetRegistrationCommentsPort getRegistrationCommentsPort;

    @MockitoBean
    private JeapAuthenticationAuditorAware jeapAuthenticationAuditorAware;

    @Test
    void givenUnknownRegistration_whenCreateComment_thenRegistrationNotFoundExceptionIsThrown() {
        assertThrows(RegistrationNotFoundException.class,
                () -> handlerUnderTest.createComment(UUID.randomUUID(), "comment"));
    }

    @Test
    void givenExistingRegistration_whenCreateComment_thenCommentIsPersisted() {
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final String comment = "Persisted integration test comment";
        final String fullName = "John Doe";
        final String preferredUsername = "JD";
        Mockito.when(jeapAuthenticationAuditorAware.getCurrentAuditor()).thenReturn(
                Optional.of(new UserAuditMetadata(fullName, preferredUsername, false)));

        handlerUnderTest.createComment(registration.getId(), comment);

        final var comments = getRegistrationCommentsPort.getCommentsByRegistrationId(registration.getId());
        assertThat(comments).hasSize(1);
        final var storedComment = comments.getFirst();
        assertThat(storedComment.getRegistration().getId()).isEqualTo(registration.getId());
        assertThat(storedComment.getComment()).isEqualTo(comment);
        assertThat(storedComment.getCreatedBy().getFullName()).isEqualTo(fullName);
        assertThat(storedComment.getCreatedBy().getPreferredUsername()).isEqualTo(preferredUsername);
        assertThat(storedComment.getCreatedAt()).isNotNull();
    }
}
