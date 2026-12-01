package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RegistrationChangeLogGenerator {

    public static RegistrationChangeLog generate() {
        return generate(null);
    }

    public static RegistrationChangeLog generate(final Function<RegistrationChangeLog.RegistrationChangeLogBuilder, RegistrationChangeLog.RegistrationChangeLogBuilder> decorator) {

        final var registrationChangeLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.REGISTRATION, RegistrationGenerator.generateAsMark(),
                RegistrationChangeTrigger.LEGACY_DATA_SYNCHRONIZATION, null
                );
        if (decorator != null) {
            return decorator.apply(registrationChangeLog.toBuilder()).build();
        }
        return registrationChangeLog;
    }
}
