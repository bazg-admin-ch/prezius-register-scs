package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframe;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetRahmenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeMarkFrameBatchProcessor extends BatchProcessor<Long> {

    private final SynchronizeMarkFrameStep synchronizeMarkFrameStep;
    private final GetRahmenPort getRahmenPort;

    public SynchronizeMarkFrameBatchProcessor(
            final SynchronizeMarkFrameStep synchronizeMarkFrameStep,
            final GetRahmenPort getRahmenPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort
                                             ) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeMarkFrameStep = synchronizeMarkFrameStep;
        this.getRahmenPort = getRahmenPort;
    }

    @Override
    protected List<Long> fetchIdList() {
        final var rahmenSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(this.getLegacyEntityTable());
        return getRahmenPort.findAllIdsAfterUpdateDate(rahmenSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<Long>> step() {
        return synchronizeMarkFrameStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.RAHMEN;
    }
}
