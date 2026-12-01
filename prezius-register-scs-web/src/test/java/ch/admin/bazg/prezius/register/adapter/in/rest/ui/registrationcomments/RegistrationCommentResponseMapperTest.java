package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrationcomments;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.register.api.ui.model.RegistrationCommentDto;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationCommentGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {RegistrationCommentResponseMapperImpl.class})
class RegistrationCommentResponseMapperTest {

    @Autowired
    private RegistrationCommentResponseMapper mapperUnderTest;

    @Test
    void givenRegistrationComment_whenToDto_thenFieldsAreMapped() {
        final var registration = RegistrationGenerator.generateAsMark();
        final String comment = "Persisted integration test comment";
        final String fullName = "John Doe";
        final String preferredUsername = "JD";
        final LocalDateTime created = LocalDateTime.now();
        final var registrationComment = RegistrationCommentGenerator.generate(rc -> rc
                .registration(registration)
                .comment(comment)
                .createdBy(new UserAuditMetadata(fullName, preferredUsername, false))
                .createdAt(created));

        final var dto = mapperUnderTest.toDto(registrationComment);
        assertThat(dto.getId()).isEqualTo(registrationComment.getId());
        assertThat(dto.getComment()).isEqualTo(registrationComment.getComment());
        assertThat(dto.getCommentBy()).isNotNull();
        assertThat(dto.getCommentBy().getFullName()).isEqualTo(fullName);
        assertThat(dto.getCommentBy().getPreferredUsername()).isEqualTo(preferredUsername);
        assertThat(dto.getCreatedAt()).isEqualTo(created);
    }

    @Test
    void givenRegistrationComments_whenToDtoList_thenAllCommentsAreMapped() {
        final var registration = RegistrationGenerator.generateAsMark();
        final RegistrationComment firstComment = RegistrationComment.builder()
                .registration(registration)
                .comment("First")
                .build();
        final RegistrationComment secondComment = RegistrationComment.builder()
                .registration(registration)
                .comment("Second")
                .build();

        final var dtoList = mapperUnderTest.toDtoList(List.of(firstComment, secondComment));

        assertThat(dtoList).hasSize(2);
        assertThat(dtoList).extracting(RegistrationCommentDto::getComment)
                           .containsExactly("First", "Second");
    }
}

