package ch.admin.bazg.prezius.register.adapter.out.persistence.jdbc;

import ch.admin.bazg.prezius.register.common.ITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class RegistrationSequenceNumberJdbcAdapterIT extends ITBase {

    @Autowired
    private RegistrationSequenceNumberJdbcAdapter adapterUnderTest;

    @MockitoSpyBean
    private JdbcTemplate jdbcTemplate;

    @Test
    void getNextLicenceRegistrationSequence_whenCalledTheFirstTime_thenReturn100001() {
        // When
        final long initial = adapterUnderTest.incrementAndGetSequenceNumber();

        // Then
        assertThat(initial).isEqualTo(100001);
    }

    @Test
    void getNextLicenceRegistrationSequence_whenCurrentNumberIs100005_thenReturn100006() {
        // Given
        this.incrementFiveTimes();

        // When
        final long initial = adapterUnderTest.incrementAndGetSequenceNumber();

        // Then
        assertThat(initial).isEqualTo(100006);
    }

    @Test
    void getNextLicenceRegistrationSequence_whenSqlError_thenThrowException() {
        // Given
        when(jdbcTemplate.queryForObject("SELECT NEXTVAL('registration_sequence')", Long.class)).thenReturn(null);

        // When / Then
        assertThrows(SequenceNumberSqlException.class, () -> adapterUnderTest.incrementAndGetSequenceNumber());
    }

    private void incrementFiveTimes() {
        for (int i = 0; i < 5; i++) {
            adapterUnderTest.incrementAndGetSequenceNumber();
        }
    }
}
