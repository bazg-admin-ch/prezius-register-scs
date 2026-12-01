package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.licenceregistration;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.BatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetBewilligungPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;

@Component
public class SynchronizeLicenceRegistrationBatchProcessor extends BatchProcessor<BewilligungCompositeKey> {

    private final SynchronizeLicenceRegistrationStep synchronizeLicenceRegistrationStep;
    private final GetBewilligungPort getBewilligungPort;

    public SynchronizeLicenceRegistrationBatchProcessor(
            final SynchronizeLicenceRegistrationStep synchronizeLicenceRegistrationStep,
            final GetBewilligungPort getBewilligungPort,
            final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
            final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort) {
        super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
        this.synchronizeLicenceRegistrationStep = synchronizeLicenceRegistrationStep;
        this.getBewilligungPort = getBewilligungPort;
    }

    @Override
    protected List<BewilligungCompositeKey> fetchIdList() {
        final var zeichenSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(getLegacyEntityTable());
        return getBewilligungPort.findAllIdsAfterUpdateDateAndTypIn(zeichenSynchronizationExecution.getLastExecutedOn(), Bewilligung.BEWILLIGUNG_TYP_WHITE_LIST);
    }

    @Override
    protected Consumer<List<BewilligungCompositeKey>> step() {
        return synchronizeLicenceRegistrationStep::synchronizeBatch;
    }

    @Override
    protected LegacyEntityTable getLegacyEntityTable() {
        return LegacyEntityTable.BEWILLIGUNG;
    }
}
