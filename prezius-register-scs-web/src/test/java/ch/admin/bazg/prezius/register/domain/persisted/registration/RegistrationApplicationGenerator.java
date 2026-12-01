package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationApplication;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RegistrationApplicationGenerator {

    public static RegistrationApplication generate() {
        return generate(null);
    }

    public static RegistrationApplication generate(final Function<RegistrationApplication.RegistrationApplicationBuilder, RegistrationApplication.RegistrationApplicationBuilder> decorator) {

        final var registrationApplication = new RegistrationApplication(
                UUID.randomUUID(),
                "BP_TEST_001",
                MarkType.RESPONSIBILITY_MARK,
                LocalDate.now(),
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        if (decorator != null) {
            return decorator.apply(registrationApplication.toBuilder()).build();
        }
        return registrationApplication;
    }
}
