package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MarkFrameToMarkRegistrationTest {

    @Test
    void createFromLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final LocalDate createdOn = LocalDate.of(2024, 10, 30);
        final MarkRegistration markRegistration = RegistrationGenerator.generateAsMark();
        final MarkFrame markFrame = MarkFrameGenerator.generate(f -> f.id(UUID.randomUUID()));

        // When
        final var result = MarkFrameToMarkRegistration.createFromLegacyData(markFrame, markRegistration, createdOn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getId().getMarkFrameId())
                .isNotNull()
                .isEqualTo(markFrame.getId());
        assertThat(result.getId().getMarkRegistrationId())
                .isNotNull()
                .isEqualTo(markRegistration.getId());
        assertThat(result.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(result.getModifiedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(result.getMarkFrame()).isEqualTo(markFrame);
        assertThat(result.getMarkRegistration()).isEqualTo(markRegistration);
    }

    @Test
    void createNew_whenCalled_thenAllFieldsAreSet() {
        // Given
        final MarkRegistration markRegistration = RegistrationGenerator.generateAsMark();
        final MarkFrame markFrame = MarkFrameGenerator.generate(f -> f.id(UUID.randomUUID()));

        // When
        final var result = MarkFrameToMarkRegistration.createNew(markFrame, markRegistration);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getId().getMarkFrameId())
                .isNotNull()
                .isEqualTo(markFrame.getId());
        assertThat(result.getId().getMarkRegistrationId())
                .isNotNull()
                .isEqualTo(markRegistration.getId());
        assertThat(result.getCreatedAt())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isEqualTo(result.getModifiedAt());
        assertThat(result.getMarkFrame()).isEqualTo(markFrame);
        assertThat(result.getMarkRegistration()).isEqualTo(markRegistration);
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenModifiedAtIsUpdated() {
        // Given
        final LocalDate createdOn = LocalDate.now().minusDays(1);
        final var markFrame = MarkFrameGenerator.generate();
        final var markRegistration = RegistrationGenerator.generateAsMark();
        final var connection = MarkFrameToMarkRegistration.createFromLegacyData(
                markFrame, markRegistration, LocalDate.now().minusYears(2));

        // When
        connection.synchronizeWithLegacyData(createdOn);

        // Then
        assertThat(connection.getMarkRegistration()).isEqualTo(markRegistration);
        assertThat(connection.getMarkFrame()).isEqualTo(markFrame);
        assertThat(connection.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(connection.getModifiedAt()).isEqualTo(createdOn.atStartOfDay());
    }
}
