package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.ListUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@RequiredArgsConstructor
@SuppressWarnings("java:S119")
public abstract class BatchProcessor<ID> {

    protected final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort;
    protected final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort;

    protected int successCount = 0;
    protected int failureCount = 0;
    protected List<ID> failedIds = List.of();

    protected abstract List<ID> fetchIdList();

    protected abstract Consumer<List<ID>> step();

    protected String getProcessorName() {
        return getClass().getSimpleName();
    }

    protected void postProcess() {
    }

    protected abstract LegacyEntityTable getLegacyEntityTable();

    public void process(final int batchSize, final int maxRetries) {
        this.resetCounters();
        this.validateBatchSize(batchSize);

        final LocalDate today = LocalDate.now();
        final List<ID> idList = fetchIdList();
        if (!idList.isEmpty()) {
            this.executeBatches(idList, batchSize, maxRetries, today);
        } else {
            log.info("{}: Completed processing, no items found to synchronize", getProcessorName());
        }

    }

    private void executeBatches(final List<ID> idList, final int batchSize, final int maxRetries, final LocalDate today) {
        log.info("{}: Starting batch processing with {} items", getProcessorName(), idList.size());
        ListUtils.partition(idList, batchSize)
                 .forEach(this::executeStep);
        final var batchSuccessfull = this.postProcessSteps(idList, today, maxRetries, batchSize);
        log.info("{}: Completed processing {} items. Successful: {}, Failed: {}. LastExecutedOn was updated? {}",
                 getProcessorName(), idList.size(), successCount, failureCount, batchSuccessfull);
    }

    private void validateBatchSize(final int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive");
        }
    }

    private boolean postProcessSteps(final List<ID> idList, final LocalDate today, final int maxRetries, final int batchSize) {
        this.postProcess();
        if (this.isFailureCountNotZero() && this.isFailureCountNotBiggerThanFiveTimesBatchSize(batchSize)) {
            log.info("{}: Start retry of {} failed items", getProcessorName(), failureCount);
            this.retryFailedIds(maxRetries);
        }
        if (failureCount == 0 && successCount > 0 && successCount == idList.size()) {
            this.postProcessOnFullSuccess(today);
            return true;
        } else {
            return false;
        }
    }

    private void executeStep(final List<ID> idList) {
        try {
            step().accept(idList);
            successCount += idList.size();

            log.info("{}: Processed batch of {} items", getProcessorName(), idList.size());
        } catch (final Exception e) {
            failureCount += idList.size();
            failedIds = ListUtils.union(failedIds, idList);
            log.error("{}: Step failed for batch with ids {}: {}",
                      getProcessorName(), idList, e.getMessage(), e);
        }
    }

    private void retryFailedIds(final int maxRetries) {
        if (failedIds.isEmpty()) {
            return;
        }

        for (int retryAttempt = 1; retryAttempt <= maxRetries; retryAttempt++) {
            attemptRetry(retryAttempt, maxRetries);
            if (failedIds.isEmpty()) {
                // All items succeeded, no need to continue retrying
                log.info("{}: Retry successful, exiting retry loop", getProcessorName());
                break;
            }
        }

    }

    private void attemptRetry(final int retryAttempt, final int maxRetries) {
        log.info("{}: Retry attempt {}/{} for {} failed items: {}",
                 getProcessorName(), retryAttempt, maxRetries,
                 failedIds.size(), failedIds);
        try {
            step().accept(failedIds);

            log.info("{}: Retry attempt {}/{} completed successfully",
                     getProcessorName(), retryAttempt, maxRetries);
            successCount += failedIds.size();
            failureCount -= failedIds.size();
            failedIds = List.of();

        } catch (final Exception e) {
            log.error("{}: Retry attempt {}/{} failed: {}",
                      getProcessorName(), retryAttempt, maxRetries, e.getMessage(), e);
        }
    }

    private void postProcessOnFullSuccess(final LocalDate legacyDataFetchedOn) {
        final var legacyDataSynchronizationExecution = getLegacyDataSynchronizationExecutionPort.getByLegacyEntity(this.getLegacyEntityTable());
        legacyDataSynchronizationExecution.updateLastExecutedOn(legacyDataFetchedOn);
        storeLegacyDataSynchronizationExecutionPort.store(legacyDataSynchronizationExecution);
    }

    private void resetCounters() {
        this.successCount = 0;
        this.failureCount = 0;
        this.failedIds = List.of();
    }

    private boolean isFailureCountNotZero() {
        return failureCount > 0;
    }

    private boolean isFailureCountNotBiggerThanFiveTimesBatchSize(final int batchSize) {
        return failureCount <= batchSize * 5;
    }

}