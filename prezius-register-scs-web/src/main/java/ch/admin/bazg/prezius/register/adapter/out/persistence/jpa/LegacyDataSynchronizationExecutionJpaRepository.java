package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LegacyDataSynchronizationExecutionJpaRepository extends JpaRepository<LegacyDataSynchronizationExecution, UUID> {

    Optional<LegacyDataSynchronizationExecution> findByLegacyEntity(LegacyEntityTable legacyEntity);
}
