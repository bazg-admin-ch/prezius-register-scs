package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationCommentsQuery;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationCommentsPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class GetRegistrationCommentsHandler implements GetRegistrationCommentsQuery {

    private final GetRegistrationCommentsPort getRegistrationCommentsPort;

    @Override
    public List<RegistrationComment> getCommentsByRegistrationId(final UUID registrationId) {
        var comments = getRegistrationCommentsPort.getCommentsByRegistrationId(registrationId);
        comments.sort((comment1, comment2) -> comment2.getCreatedAt().compareTo(comment1.getCreatedAt()));
        return comments;
    }
}
