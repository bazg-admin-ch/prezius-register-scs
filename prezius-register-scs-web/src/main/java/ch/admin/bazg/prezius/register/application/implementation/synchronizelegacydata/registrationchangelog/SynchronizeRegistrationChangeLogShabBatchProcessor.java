package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetShabPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeRegistrationChangeLogShabBatchProcessor extends BatchProcessor<Long> {

    private final SynchronizeRegistrationChangeLogShabStep synchronizeRegistrationChangeLogShabStep;
    private final GetShabPort getShabPort;

    public SynchronizeRegistrationChangeLogShabBatchProcessor(
            final SynchronizeRegistrationChangeLogShabStep synchronizeRegistrationChangeLogShabStep,
            final GetShabPort getShabPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeRegistrationChangeLogShabStep = synchronizeRegistrationChangeLogShabStep;
        this.getShabPort = getShabPort;
    }

    @Override
    protected List<Long> fetchIdList() {
        final var shabSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(getLegacyEntityTable());
        return getShabPort.findAllIdsAfterUpdateDate(shabSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<Long>> step() {
        return synchronizeRegistrationChangeLogShabStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.SHAB;
    }
}
