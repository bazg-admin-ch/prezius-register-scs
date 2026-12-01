package ch.admin.bazg.prezius.register.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("prezius.images")
public record RegistrationImageProperties(
        @NotBlank @Pattern(regexp = "^https?://\\S*[^/\\s]$") String shabImageUrl,
        @NotBlank String imageUrl) {
}