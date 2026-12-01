package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberJnPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeRegistrationChangeLogInhaberJnBatchProcessor extends BatchProcessor<InhaberJnCompositeKey> {

    private final SynchronizeRegistrationChangeLogInhaberJnStep synchronizeRegistrationChangeLogInhaberJnStep;
    private final GetInhaberJnPort getInhaberJnPort;

    public SynchronizeRegistrationChangeLogInhaberJnBatchProcessor(
            final SynchronizeRegistrationChangeLogInhaberJnStep synchronizeRegistrationChangeLogInhaberJnStep,
            final GetInhaberJnPort getInhaberJnPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeRegistrationChangeLogInhaberJnStep = synchronizeRegistrationChangeLogInhaberJnStep;
        this.getInhaberJnPort = getInhaberJnPort;
    }

    @Override
    protected List<InhaberJnCompositeKey> fetchIdList() {
        final var inhaberJnSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(getLegacyEntityTable());
        return getInhaberJnPort.findAllIdsAfterUpdateDate(inhaberJnSynchronizationExecution.getLastExecutedOn().atStartOfDay());
    }

    @Override
    protected Consumer<List<InhaberJnCompositeKey>> step() {
        return synchronizeRegistrationChangeLogInhaberJnStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.INHABER_JN;
    }
}
