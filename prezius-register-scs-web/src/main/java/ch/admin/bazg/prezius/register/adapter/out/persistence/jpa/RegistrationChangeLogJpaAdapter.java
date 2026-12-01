package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.DeleteRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class RegistrationChangeLogJpaAdapter implements StoreRegistrationChangeLogPort, GetRegistrationChangeLogPort, DeleteRegistrationChangeLogPort {

    private final RegistrationChangeLogJpaRepository registrationChangeLogRepository;

    @Override
    public RegistrationChangeLog store(final RegistrationChangeLog registrationChangeLog) {
        return registrationChangeLogRepository.save(registrationChangeLog);
    }

    @Override
    @TransactionalReadReplica
    public List<RegistrationChangeLog> getAllByLegacyShabSequenceNumbers(final List<Long> legacySequenceNumbers) {
        return registrationChangeLogRepository.getByLegacyShabSequenceNumberIn(legacySequenceNumbers);
    }

    @Override
    @TransactionalReadReplica
    public List<RegistrationChangeLog> getAllByLegacyInhaberJnCompositeKeys(final List<String> legacyInhaberJnCompositeKeys) {
        return registrationChangeLogRepository.getByLegacyInhaberJnCompositeKeyIn(legacyInhaberJnCompositeKeys);
    }

    @Override
    @TransactionalReadReplica
    public List<RegistrationChangeLog> getAllByRegistrationId(final UUID registrationId) {
        return registrationChangeLogRepository.getByRegistrationId(registrationId);
    }

    @Override
    @TransactionalReadReplica
    public boolean existsByRegistrationIdAndChangeType(final UUID registrationId, final RegistrationChangeType changeType) {
        return registrationChangeLogRepository.existsByRegistrationIdAndChangeType(registrationId, changeType);
    }

    @Override
    public void deleteByRegistrationIdAndChangeTypeAndTrigger(final UUID registrationId, final RegistrationChangeType changeType, final RegistrationChangeTrigger trigger) {
        registrationChangeLogRepository.deleteByRegistrationIdAndChangeTypeAndTrigger(registrationId, changeType, trigger);
    }
}
