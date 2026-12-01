package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
class LegacyDataSynchronizationExecutionJpaAdapter implements 
        StoreLegacyDataSynchronizationExecutionPort,
        GetLegacyDataSynchronizationExecutionPort {

    private final LegacyDataSynchronizationExecutionJpaRepository legacyDataSynchronizationExecutionJpaRepository;

    @Override
    public LegacyDataSynchronizationExecution store(final LegacyDataSynchronizationExecution legacyDataSynchronizationExecution) {
        return legacyDataSynchronizationExecutionJpaRepository.save(legacyDataSynchronizationExecution);
    }

    @Override
    public LegacyDataSynchronizationExecution getByLegacyEntity(final LegacyEntityTable legacyEntityTable) {
        return legacyDataSynchronizationExecutionJpaRepository.findByLegacyEntity(legacyEntityTable)
                .orElseGet(() -> this.store(LegacyDataSynchronizationExecution.createNew(legacyEntityTable)));
    }
}
