package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;

public interface StoreLegacyDataSynchronizationExecutionPort {

    LegacyDataSynchronizationExecution store(LegacyDataSynchronizationExecution legacyDataSynchronizationExecution);
}
