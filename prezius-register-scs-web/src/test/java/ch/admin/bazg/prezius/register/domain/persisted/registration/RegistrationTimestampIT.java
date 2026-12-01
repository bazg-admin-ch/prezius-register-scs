package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.register.common.ITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.Month;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationTimestampIT extends ITBase {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void givenPersistedRegistration_whenRegistrationChanges_thenModifiedAtIsUpdated() {
        final var registration = registrationJpaRepository.saveAndFlush(RegistrationGenerator.generateAsMark());
        final var oldModifiedAt = LocalDateTime.of(2000, Month.JANUARY, 1, 0, 0);
        jdbcTemplate.update(
                "UPDATE registration SET modified_at = ? WHERE id = ?",
                Timestamp.valueOf(oldModifiedAt),
                registration.getId());

        final var persistedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        persistedRegistration.deactivate();
        registrationJpaRepository.saveAndFlush(persistedRegistration);

        final var updatedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();

        assertThat(updatedRegistration.getModifiedAt()).isAfter(oldModifiedAt);
    }
}
