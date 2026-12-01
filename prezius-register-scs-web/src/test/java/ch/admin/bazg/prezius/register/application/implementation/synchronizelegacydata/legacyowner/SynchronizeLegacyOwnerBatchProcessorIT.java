package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.legacyowner;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecutionGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeLegacyOwnerBatchProcessorIT extends ITBase {

    private final SynchronizeLegacyOwnerBatchProcessor batchProcessorUnderTest;

    @MockitoBean
    private SynchronizeLegacyOwnerStep synchronizeLegacyOwnerStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        storageHelper.store(inhaberGenerator.generate(i -> i.seqNr(9999L).dm(LocalDate.of(2025, 4, 30))));
        storageHelper.store(inhaberGenerator.generate(i -> i.seqNr(3L).dm(LocalDate.of(2025, 5, 1))));
        storageHelper.store(inhaberGenerator.generate(i -> i.seqNr(678L).dm(LocalDate.of(2025, 5, 2))));
        storageHelper.store(inhaberGenerator.generate(i -> i.seqNr(1459L).dm(LocalDate.of(2025, 5, 3))));
        final var lastExecutedOn = LocalDate.of(2025, 5, 1);
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.INHABER).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(3L, 678L, 1459L));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeLegacyOwnerStep() {
        // Given
        final var ids = List.of(1L, 2L);

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeLegacyOwnerStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnInhaber() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.INHABER);
    }

}