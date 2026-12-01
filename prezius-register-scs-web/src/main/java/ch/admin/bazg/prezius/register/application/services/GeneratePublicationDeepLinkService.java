package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.register.application.EpublicationProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GeneratePublicationDeepLinkService {

    private final EpublicationProperties epublicationProperties;

    public String getDeepLink(final UUID publicationId) {
        if (publicationId == null) {
            return null;
        }
        return epublicationProperties.deeplinkTemplate()
                .expand(Map.of(EpublicationProperties.PUBLICATION_ID_VARIABLE, publicationId))
                .toString();
    }
}
