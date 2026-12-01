package ch.admin.bazg.prezius.register.adapter.out.persistence.jdbc;

import ch.admin.bazg.prezius.register.common.ITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyLicenceRegistrationSequenceNumberJdbcAdapterIT extends ITBase {

    @Autowired
    private LegacyLicenceRegistrationSequenceNumberJdbcAdapter adapterUnderTest;

    @Test
    void getNextLicenceRegistrationSequence_whenCalledTheFirstTime_thenReturn10001() {
        // When
        final long initial = adapterUnderTest.incrementAndGetSequenceNumber();

        // Then
        assertThat(initial).isEqualTo(10001);
    }

    @Test
    void getNextLicenceRegistrationSequence_whenCurrentNumberIs10005_thenReturn10006() {
        // Given
        this.incrementFiveTimes();

        // When
        final long initial = adapterUnderTest.incrementAndGetSequenceNumber();

        // Then
        assertThat(initial).isEqualTo(10006);
    }

    private void incrementFiveTimes() {
        for (int i = 0; i < 5; i++) {
            adapterUnderTest.incrementAndGetSequenceNumber();
        }
    }
}
