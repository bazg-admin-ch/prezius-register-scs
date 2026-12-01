package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecutionGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class LegacyDataSynchronizationExecutionJpaAdapterIT extends ITBase {

    private final LegacyDataSynchronizationExecutionJpaAdapter adapterUnderTest;
    private final LegacyDataSynchronizationExecutionJpaRepository jpaRepository;

    @Test
    void store_whenValidExecution_thenSavedWithId() {
        // Given
        final var legacyEntityTable = LegacyEntityTable.INHABER;
        final LocalDate lastExecutedOn = LocalDate.of(2023, 1, 15);
        
        final LegacyDataSynchronizationExecution execution = LegacyDataSynchronizationExecutionGenerator.generate(builder -> builder
                .legacyEntity(legacyEntityTable)
                .lastExecutedOn(lastExecutedOn));

        // When
        final LegacyDataSynchronizationExecution created = adapterUnderTest.store(execution);

        // Then
        assertThat(created.getId()).isNotNull();
        assertThat(created.getLegacyEntity()).isEqualTo(legacyEntityTable);
        assertThat(created.getLastExecutedOn()).isEqualTo(lastExecutedOn);

        final LegacyDataSynchronizationExecution found = jpaRepository.findById(created.getId()).orElseThrow();
        assertThat(found.getId()).isEqualTo(created.getId());
        assertThat(found.getLegacyEntity()).isEqualTo(legacyEntityTable);
        assertThat(found.getLastExecutedOn()).isEqualTo(lastExecutedOn);
    }

    @Test
    void getByLegacyEntity_whenExists_thenReturnsEntity() {
        // Given
        final var legacyEntityTable = LegacyEntityTable.INHABER;
        final LegacyDataSynchronizationExecution storedExecution = storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(builder ->
                builder.legacyEntity(legacyEntityTable)));

        // When
        final LegacyDataSynchronizationExecution found = adapterUnderTest.getByLegacyEntity(legacyEntityTable);

        // Then
        assertThat(found.getLegacyEntity()).isEqualTo(legacyEntityTable);
        assertThat(found.getId()).isEqualTo(storedExecution.getId());
    }

    @Test
    void getByLegacyEntity_whenDoesNotExist_thenCreateNewWithDate1970AndReturn() {
        // When
        final var found = adapterUnderTest.getByLegacyEntity(LegacyEntityTable.RAHMEN);

        // Then
        assertThat(found.getLastExecutedOn()).isEqualTo(LocalDate.of(1970, 1, 1));
    }
}
