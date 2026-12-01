package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.licenceregistration;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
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
class SynchronizeLicenceRegistrationBatchProcessorIT extends ITBase {

    private final SynchronizeLicenceRegistrationBatchProcessor batchProcessorUnderTest;

    @MockitoBean
    private SynchronizeLicenceRegistrationStep synchronizeLicenceRegistrationStep;

    @Test
    void fetchIdList_whenCalled_thenReturnBewilligungenWithTyp2And3AndLastExecutedOnBefore8_8_16() {
        // Given
        final var lastExecutedOn = LocalDate.of(2023, 8, 16);
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(99999L).typ(2).dm(LocalDate.of(2023, 8, 15))));
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(3L).typ(2).dm(LocalDate.of(2023, 8, 16))));
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(678L).typ(5).dm(LocalDate.of(2023, 8, 16))));
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(1458L).typ(3).dm(LocalDate.of(2023, 8, 17))));
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(1865L).typ(1).dm(LocalDate.of(2023, 8, 17))));
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(2001L).typ(6).dm(LocalDate.of(2023, 8, 17))));
        storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(2002L).typ(7).dm(LocalDate.of(2023, 8, 17))));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.BEWILLIGUNG).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(
                new BewilligungCompositeKey(3L, 2),
                new BewilligungCompositeKey(678L, 5),
                new BewilligungCompositeKey(1458L, 3),
                new BewilligungCompositeKey(2001L, 6),
                new BewilligungCompositeKey(2002L, 7)));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeLicenceRegistrationStep() {
        // Given
        final var ids = List.of(new BewilligungCompositeKey(1L, 2), new BewilligungCompositeKey(2L, 3));

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeLicenceRegistrationStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnBewilligung() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.BEWILLIGUNG);
    }

}