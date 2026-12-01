package ch.admin.bazg.prezius.register.application;

import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.exception.ExpirationConfigNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistrationExpirationPropertiesTest {

    @Test
    void whenTypeIsConfigured_thenReturnConfiguredYears() {
        final RegistrationExpirationProperties properties = new RegistrationExpirationProperties(Map.of(MarkType.RESPONSIBILITY_MARK.name(), 5L));

        final Long result = properties.getExpirationYearsFor(MarkType.RESPONSIBILITY_MARK);

                                                             assertThat(result).isEqualTo(5L);
    }

    @Test
    void whenTypeIsNotConfigured_thenThrowException() {
        final RegistrationExpirationProperties properties = new RegistrationExpirationProperties(Map.of(MarkType.RESPONSIBILITY_MARK.name(), 5L));

        assertThrows(ExpirationConfigNotFoundException.class, () -> properties.getExpirationYearsFor(AgreementType.AGREEMENT_TYPE_ONE));

    }

    @Test
    void whenTypeIsConfigured_thenFindOptionalReturnsValue() {
        final RegistrationExpirationProperties properties = new RegistrationExpirationProperties(Map.of(LicenceType.MELTERS_LICENCE.name(), 4L));

        final var result = properties.findOptionalExpirationYearsFor(LicenceType.MELTERS_LICENCE);

        assertThat(result).contains(4L);
    }

    @Test
    void whenTypeIsNotConfigured_thenFindOptionalReturnsEmpty() {
        final RegistrationExpirationProperties properties = new RegistrationExpirationProperties(Map.of(MarkType.RESPONSIBILITY_MARK.name(), 20L));

        final var result = properties.findOptionalExpirationYearsFor(LicenceType.ASSAYER_LICENCE);

        assertThat(result).isEmpty();
    }
}
