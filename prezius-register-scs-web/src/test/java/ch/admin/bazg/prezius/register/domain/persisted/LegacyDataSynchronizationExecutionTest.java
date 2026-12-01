package ch.admin.bazg.prezius.register.domain.persisted;

import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyDataSynchronizationExecutionTest {

    @Test
    void createNew_ShouldCreateNewExecutionWithCurrentDateAndGivenEntity() {
        // given
        final var legacyEntityTable = LegacyEntityTable.RAHMEN;

        // when
        final LegacyDataSynchronizationExecution createdExecution = LegacyDataSynchronizationExecution.createNew(legacyEntityTable);

        // then
        assertThat(createdExecution).isNotNull();
        assertThat(createdExecution.getId()).isNull();
        assertThat(createdExecution.getLegacyEntity()).isEqualTo(legacyEntityTable);
        assertThat(createdExecution.getLastExecutedOn()).isEqualTo(LocalDate.of(1970, 1, 1));
    }

    @Test
    void updateLastExecutedOn() {
        final var legacyDataSynchronizationExecution = LegacyDataSynchronizationExecutionGenerator.generate(se -> se.lastExecutedOn(LocalDate.now().minusDays(5)));

        legacyDataSynchronizationExecution.updateLastExecutedOn(LocalDate.now().plusDays(1));

        assertThat(legacyDataSynchronizationExecution.getLastExecutedOn()).isEqualTo(LocalDate.now().plusDays(1));
    }

}