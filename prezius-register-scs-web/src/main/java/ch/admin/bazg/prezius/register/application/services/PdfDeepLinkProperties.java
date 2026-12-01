package ch.admin.bazg.prezius.register.application.services;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@ConfigurationProperties(prefix = "chartera-output")
@Validated
public record PdfDeepLinkProperties(
        @NotNull URI baseUrl
) {
}
