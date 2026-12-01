package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.legacyowner.SynchronizeLegacyOwnerBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.licenceregistration.SynchronizeLicenceRegistrationBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptor.SynchronizeMarkDescriptorBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptorconnection.SynchronizeMarkDescriptorConnectionBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframe.SynchronizeMarkFrameBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframeconnection.SynchronizeMarkFrameConnectionBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markregistration.SynchronizeMarkRegistrationBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog.SynchronizeRegistrationChangeLogInhaberJnBatchProcessor;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog.SynchronizeRegistrationChangeLogShabBatchProcessor;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SynchronizeLegacyDataUseCase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * No @Transactional here because we want every batch to be a separate transaction
 */
@Component
@RequiredArgsConstructor
@Slf4j
class SynchronizeLegacyDataHandler implements SynchronizeLegacyDataUseCase {

    private final BatchProcessingProperties batchProcessingProperties;
    private final SynchronizeLegacyOwnerBatchProcessor synchronizeLegacyOwnerBatchProcessor;
    private final SynchronizeMarkFrameBatchProcessor synchronizeMarkFrameBatchProcessor;
    private final SynchronizeMarkDescriptorBatchProcessor synchronizeMarkDescriptorBatchProcessor;
    private final SynchronizeLicenceRegistrationBatchProcessor synchronizeLicenceRegistrationBatchProcessor;
    private final SynchronizeMarkRegistrationBatchProcessor synchronizeMarkRegistrationBatchProcessor;
    private final SynchronizeMarkDescriptorConnectionBatchProcessor synchronizeMarkDescriptorConnectionBatchProcessor;
    private final SynchronizeMarkFrameConnectionBatchProcessor synchronizeMarkFrameConnectionBatchProcessor;
    private final SynchronizeRegistrationChangeLogShabBatchProcessor synchronizeRegistrationChangeLogShabBatchProcessor;
    private final SynchronizeRegistrationChangeLogInhaberJnBatchProcessor synchronizeRegistrationChangeLogInhaberJnBatchProcessor;

    @Override
    public void process() {
        if (FeatureFlags.PREZIUS_3_0.isActive()) {
            log.info("Feature flag {} is active. Legacy data synchronization skipped.", FeatureFlags.PREZIUS_3_0.name());
            return;
        }

        final int batchSize = batchProcessingProperties.getBatchSize();
        final int maxRetries = batchProcessingProperties.getMaxRetries();

        log.info("Start synchronizing legacy data");
        synchronizeLegacyOwnerBatchProcessor.process(batchSize, maxRetries);
        synchronizeMarkFrameBatchProcessor.process(batchSize, maxRetries);
        synchronizeMarkDescriptorBatchProcessor.process(batchSize, maxRetries);
        synchronizeLicenceRegistrationBatchProcessor.process(batchSize, maxRetries);
        synchronizeMarkRegistrationBatchProcessor.process(batchSize, maxRetries);
        synchronizeMarkDescriptorConnectionBatchProcessor.process(batchSize, maxRetries);
        synchronizeMarkFrameConnectionBatchProcessor.process(batchSize, maxRetries);
        synchronizeRegistrationChangeLogShabBatchProcessor.process(batchSize, maxRetries);
        synchronizeRegistrationChangeLogInhaberJnBatchProcessor.process(batchSize, maxRetries);
        log.info("Finished synchronizing legacy data");
    }
}
