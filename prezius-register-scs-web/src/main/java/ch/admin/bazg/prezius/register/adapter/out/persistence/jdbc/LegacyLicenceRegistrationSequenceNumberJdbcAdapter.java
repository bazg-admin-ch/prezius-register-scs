package ch.admin.bazg.prezius.register.adapter.out.persistence.jdbc;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyLicenceRegistrationSequenceNumberPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class LegacyLicenceRegistrationSequenceNumberJdbcAdapter implements GetLegacyLicenceRegistrationSequenceNumberPort {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Retrieves the next value from the licence registration sequence.
     * Starting from 10001.
     *
     * @return the next sequence value
     */
    @Transactional
    public long incrementAndGetSequenceNumber() {
        return jdbcTemplate.queryForObject(
                "SELECT NEXTVAL('legacy_licence_registration_sequence')",
                Long.class);
    }

}
