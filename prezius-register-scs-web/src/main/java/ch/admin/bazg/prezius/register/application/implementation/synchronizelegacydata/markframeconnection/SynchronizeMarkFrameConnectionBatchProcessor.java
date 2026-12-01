package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframeconnection;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuRahmenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeMarkFrameConnectionBatchProcessor extends BatchProcessor<ZuRahmenCompositeKey> {

    private final SynchronizeMarkFrameConnectionStep synchronizeMarkFrameConnectionStep;
    private final GetZuRahmenPort getZuRahmenPort;

    public SynchronizeMarkFrameConnectionBatchProcessor(
            final SynchronizeMarkFrameConnectionStep synchronizeMarkFrameConnectionStep,
            final GetZuRahmenPort getZuRahmenPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort
    ) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeMarkFrameConnectionStep = synchronizeMarkFrameConnectionStep;
        this.getZuRahmenPort = getZuRahmenPort;
    }

    @Override
    protected List<ZuRahmenCompositeKey> fetchIdList() {
        final var zuRahmenSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(this.getLegacyEntityTable());
        return getZuRahmenPort.findAllIdsCreatedAfter(zuRahmenSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<ZuRahmenCompositeKey>> step() {
        return synchronizeMarkFrameConnectionStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.ZU_RAHMEN;
    }
}
