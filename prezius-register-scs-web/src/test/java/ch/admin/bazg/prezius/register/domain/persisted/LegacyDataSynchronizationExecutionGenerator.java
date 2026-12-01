package ch.admin.bazg.prezius.register.domain.persisted;

import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LegacyDataSynchronizationExecutionGenerator {

    public static LegacyDataSynchronizationExecution generate() {
        return generate(null);
    }

    public static LegacyDataSynchronizationExecution generate(final Function<LegacyDataSynchronizationExecution.LegacyDataSynchronizationExecutionBuilder, LegacyDataSynchronizationExecution.LegacyDataSynchronizationExecutionBuilder> decorator) {

        final var legacyDataSynchronizationExecution = new LegacyDataSynchronizationExecution(null, LegacyEntityTable.RAHMEN, LocalDate.now());
        if (decorator != null) {
            return decorator.apply(legacyDataSynchronizationExecution.toBuilder()).build();
        }
        return legacyDataSynchronizationExecution;
    }
}
