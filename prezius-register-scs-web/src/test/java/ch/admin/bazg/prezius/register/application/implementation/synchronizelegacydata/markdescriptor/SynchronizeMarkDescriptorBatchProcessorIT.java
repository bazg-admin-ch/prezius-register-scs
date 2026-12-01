package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptor;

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
class SynchronizeMarkDescriptorBatchProcessorIT extends ITBase {

    private final SynchronizeMarkDescriptorBatchProcessor batchProcessorUnderTest;

    @MockitoBean
    private SynchronizeMarkDescriptorStep synchronizeMarkDescriptorStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        final var lastExecutedOn = LocalDate.of(2024, 12, 31);
        storageHelper.store(merkmalGenerator.generate(i -> i.seqNr(9999L).dm(LocalDate.of(2024, 12, 30))));
        storageHelper.store(merkmalGenerator.generate(i -> i.seqNr(6L).dm(LocalDate.of(2024, 12, 31))));
        storageHelper.store(merkmalGenerator.generate(i -> i.seqNr(679L).dm(LocalDate.of(2025, 1, 1))));
        storageHelper.store(merkmalGenerator.generate(i -> i.seqNr(5766L).dm(LocalDate.of(2025, 1, 2))));

        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.MERKMAL).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(6L, 679L, 5766L));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeMarkDescriptorStep() {
        // Given
        final var ids = List.of(1L, 2L);

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeMarkDescriptorStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnMerkmal() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.MERKMAL);
    }

}