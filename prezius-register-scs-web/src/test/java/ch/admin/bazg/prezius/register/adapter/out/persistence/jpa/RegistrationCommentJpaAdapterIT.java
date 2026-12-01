package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationCommentGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RegistrationCommentJpaAdapterIT extends ITBase {

    private final RegistrationCommentJpaAdapter adapterUnderTest;
    private final RegistrationCommentJpaRepository registrationCommentJpaRepository;

    @Test
    void givenValidComment_whenStore_thenCommentIsPersisted() {
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final String comment = "Persisted integration test comment";
        final String fullName = "John Doe";
        final String preferredUsername = "JD";
        final var registrationComment = storageHelper.store(RegistrationCommentGenerator.generate(rc -> rc
                .registration(registration)
                .comment(comment)
                .createdBy(new UserAuditMetadata(fullName, preferredUsername, false))
                .createdAt(LocalDateTime.now())));

        final RegistrationComment storedComment = adapterUnderTest.store(registrationComment);

        final var foundComment = registrationCommentJpaRepository.findById(storedComment.getId()).orElseThrow();
        assertThat(foundComment.getId()).isEqualTo(registrationComment.getId());
        assertThat(foundComment.getRegistration().getId()).isEqualTo(registration.getId());
        assertThat(foundComment.getComment()).isEqualTo(comment);
        assertThat(foundComment.getCreatedBy().getFullName()).isEqualTo(fullName);
        assertThat(foundComment.getCreatedBy().getPreferredUsername()).isEqualTo(preferredUsername);
        assertThat(foundComment.getCreatedAt()).isNotNull();
    }

    @Test
    void givenCommentsForMultipleRegistrations_whenGetCommentsByRegistrationId_thenOnlyMatchingCommentsAreReturned() {
        final var firstRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final var secondRegistration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final var firstComment = storageHelper.store(RegistrationCommentGenerator.generate(firstRegistration));
        final var secondComment = storageHelper.store(RegistrationCommentGenerator.generate(firstRegistration));
        RegistrationCommentGenerator.generate(secondRegistration);

        final var comments = adapterUnderTest.getCommentsByRegistrationId(firstRegistration.getId());
        assertThat(comments)
                .hasSize(2)
                .allMatch(registrationComment -> List.of(firstComment.getId(), secondComment.getId()).contains(registrationComment.getId()));
    }
}
