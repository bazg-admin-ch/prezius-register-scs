package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;

import java.util.List;
import java.util.UUID;

public interface GetRegistrationChangeLogPort {

    List<RegistrationChangeLog> getAllByLegacyShabSequenceNumbers(List<Long> legacySequenceNumbers);
    List<RegistrationChangeLog> getAllByLegacyInhaberJnCompositeKeys(List<String> legacyInhaberJnCompositeKeys);
    List<RegistrationChangeLog> getAllByRegistrationId(UUID registrationId);
    boolean existsByRegistrationIdAndChangeType(UUID registrationId, RegistrationChangeType changeType);
}
