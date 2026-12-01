package ch.admin.bazg.prezius.register.application;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.util.UriTemplate;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Validated
@ConfigurationProperties("prezius.register.epublication")
public record EpublicationProperties(@NotNull UriTemplate deeplinkTemplate) {

    public static final String PUBLICATION_ID_VARIABLE = "publicationId";

    @AssertTrue(message = "deeplink-template must contain exactly the variable {" + PUBLICATION_ID_VARIABLE + "}")
    public boolean isDeeplinkTemplateVariablesValid() {
        return deeplinkTemplate == null || deeplinkTemplate.getVariableNames().equals(List.of(PUBLICATION_ID_VARIABLE));
    }

    @AssertTrue(message = "deeplink-template must expand to an absolute https URL with a host")
    public boolean isDeeplinkTemplateAbsoluteHttpsUrl() {
        if (deeplinkTemplate == null || !isDeeplinkTemplateVariablesValid()) {
            return true;
        }
        final URI uri = deeplinkTemplate.expand(Map.of(PUBLICATION_ID_VARIABLE, UUID.randomUUID()));
        return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null;
    }
}
