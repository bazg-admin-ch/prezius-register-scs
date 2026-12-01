package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptor;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetMerkmalPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeMarkDescriptorBatchProcessor extends BatchProcessor<Long> {

    private final SynchronizeMarkDescriptorStep synchronizeMarkDescriptorStep;
    private final GetMerkmalPort getMerkmalPort;

    public SynchronizeMarkDescriptorBatchProcessor(
            final SynchronizeMarkDescriptorStep synchronizeMarkDescriptorStep,
            final GetMerkmalPort getMerkmalPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort
    ) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeMarkDescriptorStep = synchronizeMarkDescriptorStep;
        this.getMerkmalPort = getMerkmalPort;
    }

    @Override
    protected List<Long> fetchIdList() {
        final var merkmalSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(this.getLegacyEntityTable());
        return getMerkmalPort.findAllIdsAfterUpdateDate(merkmalSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<Long>> step() {
        return synchronizeMarkDescriptorStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.MERKMAL;
    }
}
