package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markregistration;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeMarkRegistrationBatchProcessor extends BatchProcessor<ZeichenCompositeKey> {

    private final SynchronizeMarkRegistrationStep synchronizeMarkRegistrationStep;
    private final GetZeichenPort getZeichenPort;

    public SynchronizeMarkRegistrationBatchProcessor(
            final SynchronizeMarkRegistrationStep synchronizeMarkRegistrationStep,
            final GetZeichenPort getZeichenPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeMarkRegistrationStep = synchronizeMarkRegistrationStep;
        this.getZeichenPort = getZeichenPort;
    }

    @Override
    protected List<ZeichenCompositeKey> fetchIdList() {
        final var zeichenSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(getLegacyEntityTable());
        return getZeichenPort.findAllIdsAfterUpdateDate(zeichenSynchronizationExecution.getLastExecutedOn());
    }

    @Override
    protected Consumer<List<ZeichenCompositeKey>> step() {
        return synchronizeMarkRegistrationStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.ZEICHEN;
    }
}
