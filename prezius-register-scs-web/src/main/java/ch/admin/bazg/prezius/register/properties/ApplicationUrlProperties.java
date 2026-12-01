package ch.admin.bazg.prezius.register.properties;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@ConfigurationProperties(prefix = "application-urls")
@Validated
public record ApplicationUrlProperties(
        @NotNull URI rootUrl
) {
}
