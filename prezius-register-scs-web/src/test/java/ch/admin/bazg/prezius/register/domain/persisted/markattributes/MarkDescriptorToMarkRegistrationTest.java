package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MarkDescriptorToMarkRegistrationTest {
    @Test
    void createFromLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final LocalDate createdOn = LocalDate.of(2024, 10, 30);
        final MarkRegistration markRegistration = RegistrationGenerator.generateAsMark();
        final MarkDescriptor markDescriptor = MarkDescriptorGenerator.generate(f -> f.id(UUID.randomUUID()));

        // When
        final var result = MarkDescriptorToMarkRegistration.createFromLegacyData(markDescriptor, markRegistration, createdOn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getId().getMarkDescriptorId())
                .isNotNull()
                .isEqualTo(markDescriptor.getId());
        assertThat(result.getId().getMarkRegistrationId())
                .isNotNull()
                .isEqualTo(markRegistration.getId());
        assertThat(result.getCreatedAt()).isEqualTo(LocalDateTime.of(2024, 10, 30, 0, 0, 0, 0));
        assertThat(result.getModifiedAt()).isEqualTo(LocalDateTime.of(2024, 10, 30, 0, 0, 0, 0));
        assertThat(result.getMarkDescriptor()).isEqualTo(markDescriptor);
        assertThat(result.getMarkRegistration()).isEqualTo(markRegistration);
    }

    @Test
    void createNew_whenCalled_thenAllFieldsAreSet() {
        // Given
        final MarkRegistration markRegistration = RegistrationGenerator.generateAsMark();
        final MarkDescriptor markDescriptor = MarkDescriptorGenerator.generate(f -> f.id(UUID.randomUUID()));

        // When
        final var result = MarkDescriptorToMarkRegistration.createNew(markDescriptor, markRegistration);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getId().getMarkDescriptorId())
                .isNotNull()
                .isEqualTo(markDescriptor.getId());
        assertThat(result.getId().getMarkRegistrationId())
                .isNotNull()
                .isEqualTo(markRegistration.getId());
        assertThat(result.getCreatedAt())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isEqualTo(result.getModifiedAt());
        assertThat(result.getMarkDescriptor()).isEqualTo(markDescriptor);
        assertThat(result.getMarkRegistration()).isEqualTo(markRegistration);
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenMarkDescriptorIsUpdated() {
        final LocalDate createdOn = LocalDate.now().minusYears(1);
        final var markDescriptor = MarkDescriptorGenerator.generate();
        final var markRegistration = RegistrationGenerator.generateAsMark();
        final var connection = MarkDescriptorToMarkRegistration.createFromLegacyData(
                markDescriptor, markRegistration, createdOn);

        connection.synchronizeWithLegacyData(createdOn);

        assertThat(connection.getMarkRegistration()).isEqualTo(markRegistration);
        assertThat(connection.getMarkDescriptor()).isEqualTo(markDescriptor);
        assertThat(connection.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(connection.getModifiedAt()).isEqualTo(createdOn.atStartOfDay());
    }
}
