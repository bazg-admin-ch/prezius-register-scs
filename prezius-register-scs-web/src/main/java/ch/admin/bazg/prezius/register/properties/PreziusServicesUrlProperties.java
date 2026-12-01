package ch.admin.bazg.prezius.register.properties;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@ConfigurationProperties(prefix = "prezius-urls")
@Validated
public record PreziusServicesUrlProperties(
        @NotNull URI matchmakingServiceRootUrl,
        @NotNull URI analysisServiceRootUrl,
        @NotNull URI billingServiceRootUrl,
        @NotNull URI reportingServiceRootUrl,
        @NotNull URI applicationServiceRootUrl,
        @NotNull URI orderServiceRootUrl,
        @NotNull URI auditServiceRootUrl,
        @NotNull URI inputServiceRootUrl
) {}
