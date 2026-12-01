package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RegistrationCommentGenerator {

    public static RegistrationComment generate(final Registration registration) {
        return generate(comment -> comment.registration(registration));
    }

    public static RegistrationComment generate(final Function<RegistrationComment.RegistrationCommentBuilder, RegistrationComment.RegistrationCommentBuilder> decorator) {

        var registrationComment = RegistrationComment.createNew(
                null,
                "Comment",
                new UserAuditMetadata("John Doe", "JD", false));

        if (decorator != null) {
            registrationComment = decorator.apply(registrationComment.toBuilder()).build();
        }

        return registrationComment;
    }
}
