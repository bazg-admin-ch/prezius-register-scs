package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframeconnection;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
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
class SynchronizeMarkFrameConnectionBatchProcessorIT extends ITBase {

    private final SynchronizeMarkFrameConnectionBatchProcessor batchProcessorUnderTest;

    @MockitoBean
    private SynchronizeMarkFrameConnectionStep synchronizeMarkFrameConnectionStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        final var lastExecutedOn = LocalDate.of(2024, 12, 31);
        storageHelper.store(zuRahmenGenerator.generate(i -> i.ramSeqNr(60L).zeiSeqNr(9999L).zeiTyp(1).dc(LocalDate.of(2024, 12, 30))));
        storageHelper.store(zuRahmenGenerator.generate(i -> i.ramSeqNr(60L).zeiSeqNr(6L).zeiTyp(1).dc(LocalDate.of(2024, 12, 31))));
        storageHelper.store(zuRahmenGenerator.generate(i -> i.ramSeqNr(60L).zeiSeqNr(6L).zeiTyp(2).dc(LocalDate.of(2024, 12, 31))));
        storageHelper.store(zuRahmenGenerator.generate(i -> i.ramSeqNr(70L).zeiSeqNr(7L).zeiTyp(2).dc(LocalDate.of(2025, 1, 1))));
        storageHelper.store(zuRahmenGenerator.generate(i -> i.ramSeqNr(80L).zeiSeqNr(8L).zeiTyp(3).dc(LocalDate.of(2025, 1, 2))));

        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.ZU_RAHMEN).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(
                new ZuRahmenCompositeKey(60L, 6L, 1),
                new ZuRahmenCompositeKey(60L, 6L, 2),
                new ZuRahmenCompositeKey(70L, 7L, 2),
                new ZuRahmenCompositeKey(80L, 8L, 3)));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeMarkFrameConnectionStep() {
        // Given
        final var ids = List.of(new ZuRahmenCompositeKey(1L, 10L, 1), new ZuRahmenCompositeKey(3L, 30L, 3));

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeMarkFrameConnectionStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnZuRahmen() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.ZU_RAHMEN);
    }
}
