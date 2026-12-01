package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;

public interface GetLegacyDataSynchronizationExecutionPort {

    LegacyDataSynchronizationExecution getByLegacyEntity(LegacyEntityTable legacyEntityTable);
}
