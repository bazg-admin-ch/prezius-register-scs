package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyDataSynchronizationExecutionPort;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.Getter;
import lombok.Setter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BatchProcessorTest {

    private TestBatchProcessor batchProcessor;
    private Consumer<List<Integer>> batchStepMock;

    @Mock
    private GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPortMock;
    @Mock
    private StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPortMock;
    @Mock
    private LegacyDataSynchronizationExecution mockLegacyDataSynchronizationExecution;

    @BeforeEach
    void setUp() {
        // Creating a type-safe mock for the Consumer
        @SuppressWarnings("unchecked")
        final Consumer<List<Integer>> mock = (Consumer<List<Integer>>) mock(Consumer.class);
        batchStepMock = mock;

        batchProcessor = new TestBatchProcessor(batchStepMock, getLegacyDataSynchronizationExecutionPortMock, storeLegacyDataSynchronizationExecutionPortMock);
    }

    @Test
    void whenIdListIsEmpty_thenDoNotCallAnyBatchStep() {
        // Given
        batchProcessor.setIdList(List.of());

        // When
        batchProcessor.process(2, 3);

        // Then
        verify(batchStepMock, never()).accept(anyList());
    }

    @Test
    void whenAllBatchesAreSuccessful_thenUpdateLastExecutedOn() {
        // Given
        batchProcessor.setIdList(List.of(1, 2, 3, 4, 5));
        when(getLegacyDataSynchronizationExecutionPortMock.getByLegacyEntity(any())).thenReturn(mockLegacyDataSynchronizationExecution);

        // When
        batchProcessor.process(2, 3);

        // Then
        verify(batchStepMock, times(3)).accept(anyList());
        verify(batchStepMock).accept(List.of(1, 2));
        verify(batchStepMock).accept(List.of(3, 4));
        verify(batchStepMock).accept(List.of(5));
        verifyNoMoreInteractions(batchStepMock);

        assertTrue(batchProcessor.isPostProcessCalled());
        assertEquals(0, batchProcessor.getFailureCount());
        assertEquals(5, batchProcessor.getSuccessCount());
        assertThat(batchProcessor.getFailedIds()).isEqualTo(List.of());
        verify(mockLegacyDataSynchronizationExecution).updateLastExecutedOn(LocalDate.now());
        verify(storeLegacyDataSynchronizationExecutionPortMock).store(mockLegacyDataSynchronizationExecution);
    }

    @Test
    void whenFirstBatchFails_thenFollowingBatchesShouldStillBeProcessedAndFailedBatchesShouldBeRetried() {
        // Given
        batchProcessor.setIdList(List.of(1, 2, 3, 4, 5));

        // Make the first batch fail
        doThrow(new RuntimeException("First batch failed"))
                .when(batchStepMock).accept(List.of(1, 2));

        // When
        batchProcessor.process(2, 3);

        // Then
        verify(batchStepMock, times(6)).accept(anyList());
        verify(batchStepMock, times(4)).accept(List.of(1, 2)); // Normal batch and 3 retry batches
        verify(batchStepMock).accept(List.of(3, 4));
        verify(batchStepMock).accept(List.of(5));
        verifyNoMoreInteractions(batchStepMock);

        assertTrue(batchProcessor.isPostProcessCalled());
        assertEquals(2, batchProcessor.getFailureCount());
        assertEquals(3, batchProcessor.getSuccessCount());
        assertThat(batchProcessor.getFailedIds()).isEqualTo(List.of(1, 2));
        verify(mockLegacyDataSynchronizationExecution, never()).updateLastExecutedOn(any());
        verify(storeLegacyDataSynchronizationExecutionPortMock, never()).store(any());
    }

    @Test
    void whenSomeBatchesFail_thenOtherBatchesShouldStillBeProcessedAndFailedBatchesShouldBeRetried() {
        // Given
        batchProcessor.setIdList(List.of(1, 2, 3, 4, 5, 6, 7));

        // Make the second and last batch fail
        doNothing().when(batchStepMock).accept(List.of(1, 2));
        doThrow(new RuntimeException("Second batch failed"))
                .when(batchStepMock).accept(List.of(3, 4));
        doNothing().when(batchStepMock).accept(List.of(5, 6));
        doThrow(new RuntimeException("Last batch failed"))
                .when(batchStepMock).accept(List.of(7));
        doThrow(new RuntimeException("Retry batch failed"))
                .when(batchStepMock).accept(List.of(3, 4, 7));

        // When
        batchProcessor.process(2, 4);

        // Then
        verify(batchStepMock, times(8)).accept(anyList());
        verify(batchStepMock).accept(List.of(1, 2));
        verify(batchStepMock).accept(List.of(3, 4));
        verify(batchStepMock).accept(List.of(5, 6));
        verify(batchStepMock).accept(List.of(7));
        verify(batchStepMock, times(4)).accept(List.of(3, 4, 7)); // Retry batches
        verifyNoMoreInteractions(batchStepMock);

        assertTrue(batchProcessor.isPostProcessCalled());
        assertEquals(3, batchProcessor.getFailureCount());
        assertEquals(4, batchProcessor.getSuccessCount());
        assertThat(batchProcessor.getFailedIds()).isEqualTo(List.of(3, 4, 7));
        verify(mockLegacyDataSynchronizationExecution, never()).updateLastExecutedOn(any());
        verify(storeLegacyDataSynchronizationExecutionPortMock, never()).store(any());
    }

    @Test
    void whenSomeBatchesFailButRetryWasSuccessful_thenAllBatchesWereSuccessful() {
        // Given
        batchProcessor.setIdList(List.of(1, 2, 3, 4, 5, 6, 7));

        // Make the second and last batch fail
        doNothing().when(batchStepMock).accept(List.of(1, 2));
        doThrow(new RuntimeException("Second batch failed"))
                .when(batchStepMock).accept(List.of(3, 4));
        doNothing().when(batchStepMock).accept(List.of(5, 6));
        doThrow(new RuntimeException("Last batch failed"))
                .when(batchStepMock).accept(List.of(7));
        doNothing().when(batchStepMock).accept(List.of(3, 4, 7)); // Retry batch

        when(getLegacyDataSynchronizationExecutionPortMock.getByLegacyEntity(any())).thenReturn(mockLegacyDataSynchronizationExecution);

        // When
        batchProcessor.process(2, 2);

        // Then
        verify(batchStepMock, times(5)).accept(anyList());
        verify(batchStepMock).accept(List.of(1, 2));
        verify(batchStepMock).accept(List.of(3, 4));
        verify(batchStepMock).accept(List.of(5, 6));
        verify(batchStepMock).accept(List.of(7));
        verify(batchStepMock).accept(List.of(3, 4, 7)); // Retried once because it was successful
        verifyNoMoreInteractions(batchStepMock);

        assertTrue(batchProcessor.isPostProcessCalled());
        assertEquals(0, batchProcessor.getFailureCount());
        assertEquals(7, batchProcessor.getSuccessCount());
        assertThat(batchProcessor.getFailedIds()).isEqualTo(List.of());
        verify(mockLegacyDataSynchronizationExecution).updateLastExecutedOn(LocalDate.now());
        verify(storeLegacyDataSynchronizationExecutionPortMock).store(mockLegacyDataSynchronizationExecution);
    }

    @Test
    void whenFailureCountIsGreaterThanFiveTimesTheBatchSize_thenDoNotRetry() {

        // Given
        batchProcessor.setIdList(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13));
        doNothing().when(batchStepMock).accept(List.of(1, 2));
        doThrow(new RuntimeException("Second batch failed"))
                .when(batchStepMock).accept(List.of(3, 4));
        doThrow(new RuntimeException("Third batch failed"))
                .when(batchStepMock).accept(List.of(5, 6));
        doThrow(new RuntimeException("Fourth batch failed"))
                .when(batchStepMock).accept(List.of(7, 8));
        doThrow(new RuntimeException("Fifth batch failed"))
                .when(batchStepMock).accept(List.of(9, 10));
        doThrow(new RuntimeException("Sixth batch failed"))
                .when(batchStepMock).accept(List.of(11, 12));
        doThrow(new RuntimeException("Seventh batch failed"))
                .when(batchStepMock).accept(List.of(13));

        // When
        batchProcessor.process(2, 4);

        // Then
        verify(batchStepMock, times(7)).accept(anyList());
        verifyNoMoreInteractions(batchStepMock);

        assertTrue(batchProcessor.isPostProcessCalled());
        assertEquals(11, batchProcessor.getFailureCount());
        assertEquals(2, batchProcessor.getSuccessCount());
        assertThat(batchProcessor.getFailedIds()).isEqualTo(List.of(3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13));
        verify(mockLegacyDataSynchronizationExecution, never()).updateLastExecutedOn(any());
        verify(storeLegacyDataSynchronizationExecutionPortMock, never()).store(any());
    }

    @Test
    void whenFailureCountIsEqualThanFiveTimesTheBatchSize_thenDoRetry() {
        when(getLegacyDataSynchronizationExecutionPortMock.getByLegacyEntity(any())).thenReturn(mockLegacyDataSynchronizationExecution);

        // Given
        batchProcessor.setIdList(List.of(3, 4, 5, 6, 7, 8, 9, 10, 11, 12));
        doThrow(new RuntimeException("First batch failed"))
                .when(batchStepMock).accept(List.of(3, 4));
        doThrow(new RuntimeException("Second batch failed"))
                .when(batchStepMock).accept(List.of(5, 6));
        doThrow(new RuntimeException("Third batch failed"))
                .when(batchStepMock).accept(List.of(7, 8));
        doThrow(new RuntimeException("Fourth batch failed"))
                .when(batchStepMock).accept(List.of(9, 10));
        doThrow(new RuntimeException("Fifth batch failed"))
                .when(batchStepMock).accept(List.of(11, 12));

        // When
        batchProcessor.process(2, 3);

        // Then
        verify(batchStepMock, times(5 + 1)).accept(anyList()); // 5 batches + 1 retry
        verifyNoMoreInteractions(batchStepMock);

        assertTrue(batchProcessor.isPostProcessCalled());
        assertEquals(0, batchProcessor.getFailureCount());
        assertEquals(10, batchProcessor.getSuccessCount());
        assertThat(batchProcessor.getFailedIds()).isEqualTo(List.of());
        verify(mockLegacyDataSynchronizationExecution).updateLastExecutedOn(LocalDate.now());
        verify(storeLegacyDataSynchronizationExecutionPortMock).store(mockLegacyDataSynchronizationExecution);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void whenBatchSizeIsInvalid_thenThrowException(final int batchSize) {
        // Given
        batchProcessor.setIdList(List.of(1, 2, 3));

        // When/Then
        assertThrows(IllegalArgumentException.class,
                () -> batchProcessor.process(batchSize, 2));
    }

    @Test
    void getProcessorName_whenCalled_thenReturnSimpleName() {
        assertThat(batchProcessor.getProcessorName()).isEqualTo("TestBatchProcessor");
    }

    /**
     * Test implementation of BatchProcessor for testing purposes
     */
    private static class TestBatchProcessor extends BatchProcessor<Integer> {
        private final Consumer<List<Integer>> mockStep;
        @Setter
        private List<Integer> idList = new ArrayList<>();
        @Getter
        private boolean postProcessCalled = false;

        public TestBatchProcessor(
                final Consumer<List<Integer>> mockStep,
                final GetLegacyDataSynchronizationExecutionPort getLegacyDataSynchronizationExecutionPort,
                final StoreLegacyDataSynchronizationExecutionPort storeLegacyDataSynchronizationExecutionPort) {
            super(getLegacyDataSynchronizationExecutionPort, storeLegacyDataSynchronizationExecutionPort);
            this.mockStep = mockStep;
        }

        public int getSuccessCount() {
            return super.successCount;
        }

        public int getFailureCount() {
            return super.failureCount;
        }

        public List<Integer> getFailedIds() {
            return super.failedIds;
        }

        @Override
        protected List<Integer> fetchIdList() {
            return this.idList;
        }

        @Override
        protected Consumer<List<Integer>> step() {
            return mockStep;
        }

        @Override
        protected void postProcess() {
            this.postProcessCalled = true;
        }

        @Override
        protected LegacyEntityTable getLegacyEntityTable() {
            return LegacyEntityTable.RAHMEN;
        }
    }
}
