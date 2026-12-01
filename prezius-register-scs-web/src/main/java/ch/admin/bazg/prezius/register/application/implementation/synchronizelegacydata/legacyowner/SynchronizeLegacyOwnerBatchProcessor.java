package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.legacyowner;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeLegacyOwnerBatchProcessor extends BatchProcessor<Long> {

    private final SynchronizeLegacyOwnerStep synchronizeLegacyOwnerStep;
    private final GetInhaberPort getInhaberPort;

    public SynchronizeLegacyOwnerBatchProcessor(
            final SynchronizeLegacyOwnerStep synchronizeLegacyOwnerStep,
            final GetInhaberPort getInhaberPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeLegacyOwnerStep = synchronizeLegacyOwnerStep;
        this.getInhaberPort = getInhaberPort;
    }

    @Override
    protected List<Long> fetchIdList() {
        final var inhaberSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(getLegacyEntityTable());
        return getInhaberPort.findAllIdsAfterUpdateDate(inhaberSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<Long>> step() {
        return synchronizeLegacyOwnerStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.INHABER;
    }
}
