package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframe;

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
class SynchronizeMarkFrameBatchProcessorIT extends ITBase {

    private final SynchronizeMarkFrameBatchProcessor batchProcessorUnderTest;

    @MockitoBean
    private SynchronizeMarkFrameStep synchronizeMarkFrameStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        storageHelper.store(rahmenGenerator.generate(r -> r.seqNr(99999L).dm(LocalDate.of(2025, 5, 2))));
        storageHelper.store(rahmenGenerator.generate(r -> r.seqNr(4L).dm(LocalDate.of(2025, 5, 3))));
        storageHelper.store(rahmenGenerator.generate(r -> r.seqNr(648L).dm(LocalDate.of(2025, 5, 4))));
        storageHelper.store(rahmenGenerator.generate(r -> r.seqNr(4458L).dm(LocalDate.of(2025, 5, 5))));

        final var lastExecutedOn = LocalDate.of(2025, 5, 3);
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.RAHMEN).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(4L, 648L, 4458L));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeMarkFrameStep() {
        // Given
        final var ids = List.of(1L, 2L);

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeMarkFrameStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnRahmen() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.RAHMEN);
    }

}