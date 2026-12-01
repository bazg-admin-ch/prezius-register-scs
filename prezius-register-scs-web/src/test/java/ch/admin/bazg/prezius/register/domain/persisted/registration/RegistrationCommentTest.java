package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationCommentTest {

    @Test
    void givenRegistrationAndComment_whenCreateNew_thenRegistrationCommentIsInitialized() {
        final Registration registration = RegistrationGenerator.generateAsMark();
        final String commentText = "New internal comment";
        final String fullName = "John Doe";
        final String preferredUsername = "JD";
        final UserAuditMetadata userAuditMetadata = new UserAuditMetadata(fullName, preferredUsername, false);

        final RegistrationComment registrationComment = RegistrationComment.createNew(registration, commentText, userAuditMetadata);

        assertThat(registrationComment.getId()).isNotNull();
        assertThat(registrationComment.getRegistration()).isEqualTo(registration);
        assertThat(registrationComment.getComment()).isEqualTo(commentText);
        assertThat(registrationComment.getCreatedBy().getFullName()).isEqualTo(fullName);
        assertThat(registrationComment.getCreatedBy().getPreferredUsername()).isEqualTo(preferredUsername);
        assertThat(registrationComment.getCreatedAt()).isNotNull();
    }
}
