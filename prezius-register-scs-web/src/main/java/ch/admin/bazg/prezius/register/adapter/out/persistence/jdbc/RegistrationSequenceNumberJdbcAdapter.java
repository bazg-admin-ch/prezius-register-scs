package ch.admin.bazg.prezius.register.adapter.out.persistence.jdbc;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationSequenceNumberPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class RegistrationSequenceNumberJdbcAdapter implements GetRegistrationSequenceNumberPort {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Retrieves the next value from the registration sequence.
     * Starting from 100001.
     *
     * @return the next sequence value
     */
    @Transactional
    public long incrementAndGetSequenceNumber() throws SequenceNumberSqlException {
        var sequenceNumber = jdbcTemplate.queryForObject(
                "SELECT NEXTVAL('registration_sequence')",
                Long.class);

        if (sequenceNumber == null) {
            throw new SequenceNumberSqlException();
        }

        return sequenceNumber;
    }

}
