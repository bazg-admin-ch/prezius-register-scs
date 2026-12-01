package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationCommentGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetRegistrationCommentsHandlerIT extends ITBase {

    private final GetRegistrationCommentsHandler handlerUnderTest;

    @Test
    void givenCommentsForMultipleRegistrations_whenGetCommentsByRegistrationId_thenOnlyMatchingCommentsAreReturnedInDescendingOrder() {
        final var firstRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final var secondRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final var firstComment = storageHelper.store(RegistrationCommentGenerator.generate(firstRegistration));
        final var secondComment = storageHelper.store(RegistrationCommentGenerator.generate(firstRegistration));
        RegistrationCommentGenerator.generate(secondRegistration);

        final var comments = handlerUnderTest.getCommentsByRegistrationId(firstRegistration.getId());

        assertThat(comments).hasSize(2);
        assertThat(comments.getFirst().getId()).isEqualTo(secondComment.getId());
        assertThat(comments.get(1).getId()).isEqualTo(firstComment.getId());
    }
}
