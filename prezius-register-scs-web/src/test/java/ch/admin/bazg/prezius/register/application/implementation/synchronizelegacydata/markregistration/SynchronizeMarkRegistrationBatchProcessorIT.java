package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markregistration;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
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
class SynchronizeMarkRegistrationBatchProcessorIT extends ITBase {

    private final SynchronizeMarkRegistrationBatchProcessor batchProcessorUnderTest;

    @MockitoBean
    private SynchronizeMarkRegistrationStep synchronizeMarkRegistrationStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        final var lastExecutedOn = LocalDate.of(2023, 8, 16);
        storageHelper.store(zeichenGenerator.generate(z -> z.seqNr(99999L).dm(LocalDate.of(2023, 8, 15))));
        storageHelper.store(zeichenGenerator.generate(z -> z.seqNr(3L).typ(1).dm(LocalDate.of(2023, 8, 16))));
        storageHelper.store(zeichenGenerator.generate(z -> z.seqNr(678L).typ(2).dm(LocalDate.of(2023, 8, 16))));
        storageHelper.store(zeichenGenerator.generate(z -> z.seqNr(1458L).typ(3).dm(LocalDate.of(2023, 8, 17))));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.ZEICHEN).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(
                new ZeichenCompositeKey(3L, 1),
                new ZeichenCompositeKey(678L, 2),
                new ZeichenCompositeKey(1458L, 3)));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeMarkRegistrationStep() {
        // Given
        final var ids = List.of(new ZeichenCompositeKey(1L, 1), new ZeichenCompositeKey(2L, 1));

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeMarkRegistrationStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnZeichen() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.ZEICHEN);
    }

}