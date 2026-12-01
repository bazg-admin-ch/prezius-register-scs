package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptorconnection;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuMerkmalPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeMarkDescriptorConnectionBatchProcessor extends BatchProcessor<ZuMerkmalCompositeKey> {

    private final SynchronizeMarkDescriptorConnectionStep synchronizeMarkDescriptorConnectionStep;
    private final GetZuMerkmalPort getZuMerkmalPort;

    public SynchronizeMarkDescriptorConnectionBatchProcessor(
            final SynchronizeMarkDescriptorConnectionStep synchronizeMarkDescriptorConnectionStep,
            final GetZuMerkmalPort getZuMerkmalPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort
                                                            ) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeMarkDescriptorConnectionStep = synchronizeMarkDescriptorConnectionStep;
        this.getZuMerkmalPort = getZuMerkmalPort;
    }

    @Override
    protected List<ZuMerkmalCompositeKey> fetchIdList() {
        final var zuMerkmalSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(this.getLegacyEntityTable());
        return getZuMerkmalPort.findAllIdsCreatedAfter(zuMerkmalSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<ZuMerkmalCompositeKey>> step() {
        return synchronizeMarkDescriptorConnectionStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.ZU_MERKMAL;
    }
}
