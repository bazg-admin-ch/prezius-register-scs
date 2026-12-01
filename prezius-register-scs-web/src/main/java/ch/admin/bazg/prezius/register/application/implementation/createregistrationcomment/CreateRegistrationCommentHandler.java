package ch.admin.bazg.prezius.register.application.implementation.createregistrationcomment;

import ch.admin.bazg.prezius.common.audit.JeapAuthenticationAuditorAware;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationCommentUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationCommentPort;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class CreateRegistrationCommentHandler implements CreateRegistrationCommentUseCase {

    private final GetRegistrationPort getRegistrationPort;
    private final StoreRegistrationCommentPort storeRegistrationCommentPort;
    private final JeapAuthenticationAuditorAware jeapAuthenticationAuditorAware;

    @Override
    public void createComment(final UUID registrationId, final String comment) {
        final var registration = getRegistrationPort.getById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(registrationId));
        final var createdBy = this.jeapAuthenticationAuditorAware.getCurrentAuditor().orElse(null);
        final var registrationComment = RegistrationComment.createNew(registration, comment, createdBy);
        storeRegistrationCommentPort.store(registrationComment);
    }
}
