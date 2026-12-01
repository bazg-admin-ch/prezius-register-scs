package ch.admin.bazg.prezius.register.application;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.exception.ExpirationConfigNotFoundException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Map;
import java.util.Optional;

@Validated
@ConfigurationProperties("prezius.registration")
public record RegistrationExpirationProperties(
        @NotNull Map<String, @Positive Long> expirationYears
) {

    public long getExpirationYearsFor(final RegistrationDetailType registrationDetailType) {
        final Long years = expirationYears.get(registrationDetailType.getName());
        if (years == null) {
            throw new ExpirationConfigNotFoundException(registrationDetailType);
        }
        return years;
    }

    public Optional<Long> findOptionalExpirationYearsFor(final RegistrationDetailType registrationDetailType) {
        return Optional.ofNullable(expirationYears.get(registrationDetailType.getName()));
    }
}
