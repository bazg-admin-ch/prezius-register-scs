package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.register.domain.legacy.LegacyEntity;
import ch.admin.bazg.prezius.register.domain.persisted.HasTimestamps;
import lombok.EqualsAndHashCode;
import lombok.Value;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbstractSynchronizationStepTest {

    @Spy
    private TestSynchronizationStep synchronizationStep;
    
    @Test
    void synchronizeBatch_whenThreeLegacyEntitiesAreFetchedButOnlyTwoArePresent_thenCallOnceCreateAndTwiceUpdate() {
        // Given
        final List<Long> idList = Arrays.asList(1L, 2L, 3L);
        final var legacyEntity1Newer = new TestLegacyEntity(1L, LocalDate.now().plusDays(1));
        final var legacyEntity2Older = new TestLegacyEntity(2L, LocalDate.now().minusDays(1));
        final var legacyEntity3 = new TestLegacyEntity(3L, LocalDate.now());
        final var preziusEntity1 = new TestPreziusEntity(LocalDateTime.now());
        final var preziusEntity2 = new TestPreziusEntity(LocalDateTime.now());
        final var preziusEntitiesMap = Map.of(1L, preziusEntity1, 2L, preziusEntity2);
        final List<TestLegacyEntity> legacyEntities = Arrays.asList(legacyEntity1Newer, legacyEntity2Older, legacyEntity3);
        
        when(synchronizationStep.fetchLegacyEntities(any())).thenReturn(legacyEntities);
        when(synchronizationStep.fetchPreziusEntitiesMap(any())).thenReturn(preziusEntitiesMap);
        
        // When
        synchronizationStep.synchronizeBatch(idList);
        
        // Then
        verify(synchronizationStep, times(2)).updatePreziusEntityIfLegacyEntityIsNewer(any(), any());
        verify(synchronizationStep, times(1)).createNewPreziusEntity(any());
    }

    @Test
    void whenPreziusEntityDoesNotExist_thenCallCreateNew() {
        // Given
        final List<Long> idList = List.of(7L);
        final TestLegacyEntity otherLegacyEntity = new TestLegacyEntity(7L, LocalDate.now());
        final var preziusEntity1 = new TestPreziusEntity(LocalDateTime.now());
        when(synchronizationStep.fetchLegacyEntities(any())).thenReturn(List.of(otherLegacyEntity));
        when(synchronizationStep.fetchPreziusEntitiesMap(any())).thenReturn(Map.of(99L, preziusEntity1));

        // When
        synchronizationStep.synchronizeBatch(idList);

        // Then
        verify(synchronizationStep, never()).updatePreziusEntityIfLegacyEntityIsNewer(any(), any());
        verify(synchronizationStep, never()).updatePreziusEntity(any(), any());
        verify(synchronizationStep).createNewPreziusEntity(otherLegacyEntity);
    }

    @Test
    void whenLegacyEntityHasBeenUpdatedAfterPreziusEntity_thenCallUpdate() {
        // Given
        final List<Long> idList = List.of(2L);
        final TestLegacyEntity legacyEntityUpdatedToday = new TestLegacyEntity(2L, LocalDate.now());
        final TestPreziusEntity preziusEntityUpdatedYesterday = new TestPreziusEntity(LocalDateTime.now().minusDays(1));
        when(synchronizationStep.fetchLegacyEntities(any())).thenReturn(List.of(legacyEntityUpdatedToday));
        when(synchronizationStep.fetchPreziusEntitiesMap(any())).thenReturn(Map.of(2L, preziusEntityUpdatedYesterday));

        // When
        synchronizationStep.synchronizeBatch(idList);

        // Then
        verify(synchronizationStep, never()).createNewPreziusEntity(any());
        verify(synchronizationStep).updatePreziusEntityIfLegacyEntityIsNewer(legacyEntityUpdatedToday, preziusEntityUpdatedYesterday);
        verify(synchronizationStep).updatePreziusEntity(legacyEntityUpdatedToday, preziusEntityUpdatedYesterday);
    }

    @Test
    void whenLegacyEntityHasBeenUpdatedOnTheSameDayAsPreziusEntity_thenCallUpdate() {
        // Given
        final List<Long> idList = List.of(3L);
        final TestLegacyEntity legacyEntityUpdatedToday = new TestLegacyEntity(3L, LocalDate.now());
        final TestPreziusEntity preziusEntityUpdatedToday = new TestPreziusEntity(LocalDateTime.now());
        when(synchronizationStep.fetchLegacyEntities(any())).thenReturn(List.of(legacyEntityUpdatedToday));
        when(synchronizationStep.fetchPreziusEntitiesMap(any())).thenReturn(Map.of(3L, preziusEntityUpdatedToday));

        // When
        synchronizationStep.synchronizeBatch(idList);

        // Then
        verify(synchronizationStep, never()).createNewPreziusEntity(any());
        verify(synchronizationStep).updatePreziusEntityIfLegacyEntityIsNewer(legacyEntityUpdatedToday, preziusEntityUpdatedToday);
        verify(synchronizationStep).updatePreziusEntity(legacyEntityUpdatedToday, preziusEntityUpdatedToday);
    }

    @Test
    void whenLegacyEntityHasBeenUpdatedBeforePreziusEntity_thenDoNotCallUpdate() {
        // Given
        final List<Long> idList = List.of(5L);
        final TestLegacyEntity legacyEntityUpdatedYesterday = new TestLegacyEntity(5L, LocalDate.now().minusDays(1));
        final TestPreziusEntity preziusEntityUpdatedToday = new TestPreziusEntity(LocalDateTime.now());
        when(synchronizationStep.fetchLegacyEntities(any())).thenReturn(List.of(legacyEntityUpdatedYesterday));
        when(synchronizationStep.fetchPreziusEntitiesMap(any())).thenReturn(Map.of(5L, preziusEntityUpdatedToday));

        // When
        synchronizationStep.synchronizeBatch(idList);

        // Then
        verify(synchronizationStep, never()).createNewPreziusEntity(any());
        verify(synchronizationStep).updatePreziusEntityIfLegacyEntityIsNewer(legacyEntityUpdatedYesterday, preziusEntityUpdatedToday);
        verify(synchronizationStep, never()).updatePreziusEntity(any(), any());
    }
    
    @Test
    @SuppressWarnings("unchecked")
    void shouldUseImmutableCopyOfInput() {
        // Given
        final List<Long> idList = Arrays.asList(1L, 2L);
        final ArgumentCaptor<List<Long>> idListCaptor = ArgumentCaptor.forClass(List.class);

        when(synchronizationStep.fetchLegacyEntities(any())).thenReturn(Collections.emptyList());
        when(synchronizationStep.fetchPreziusEntitiesMap(any())).thenReturn(Collections.emptyMap());
        
        // When
        synchronizationStep.synchronizeBatch(idList);
        
        // Then
        verify(synchronizationStep).fetchPreziusEntitiesMap(idListCaptor.capture());
        final List<Long> capturedList = idListCaptor.getValue();
        
        // The captured list should be immutable
        org.junit.jupiter.api.Assertions.assertThrows(
            UnsupportedOperationException.class,
            () -> capturedList.add(3L)
        );
    }

    /**
     * Test implementation of AbstractSynchronizationStep for testing purposes
     */
    private static class TestSynchronizationStep extends AbstractSynchronizationStep<Long, TestLegacyEntity, TestPreziusEntity> {
        
        @Override
        public List<TestLegacyEntity> fetchLegacyEntities(final List<Long> legacyIdList) {
            return Collections.emptyList();
        }
        
        @Override
        public Map<Long, TestPreziusEntity> fetchPreziusEntitiesMap(final List<Long> legacyIdList) {
            return Collections.emptyMap();
        }

        @Override
        public void createNewPreziusEntity(final TestLegacyEntity legacyEntity) {
            // Test implementation
        }
        
        @Override
        public void updatePreziusEntity(final TestLegacyEntity legacyEntity, final TestPreziusEntity preziusEntity) {
            // Test implementation
        }

    }

    @EqualsAndHashCode(callSuper = true)
    @Value
    private static class TestLegacyEntity extends LegacyEntity<Long> {
        Long id;
        LocalDate dm;
    }

    private record TestPreziusEntity(LocalDateTime createdAt) implements HasTimestamps {
        @Override
        public LocalDateTime getModifiedAt() {
            return createdAt;
        }
        @Override
        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}
