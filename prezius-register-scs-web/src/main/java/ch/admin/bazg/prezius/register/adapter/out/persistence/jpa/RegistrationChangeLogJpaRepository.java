package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RegistrationChangeLogJpaRepository extends JpaRepository<RegistrationChangeLog, UUID> {

    List<RegistrationChangeLog> getByLegacyShabSequenceNumberIn(List<Long> legacyShabSequenceNumbers);
    List<RegistrationChangeLog> getByLegacyInhaberJnCompositeKeyIn(List<String> legacyInhaberJnCompositeKeys);
    List<RegistrationChangeLog> getByRegistrationId(UUID registrationId);
    boolean existsByRegistrationIdAndChangeType(UUID registrationId, RegistrationChangeType changeType);
    void deleteByRegistrationIdAndChangeTypeAndTrigger(UUID registrationId, RegistrationChangeType changeType, RegistrationChangeTrigger trigger);
}
