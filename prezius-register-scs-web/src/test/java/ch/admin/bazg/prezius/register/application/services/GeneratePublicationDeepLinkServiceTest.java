package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.register.application.EpublicationProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GeneratePublicationDeepLinkServiceTest {

    private final GeneratePublicationDeepLinkService serviceUnderTest = new GeneratePublicationDeepLinkService(
            new EpublicationProperties(new UriTemplate("https://preview.epublication.ch/announcements/{publicationId}")));

    @Test
    void getDeepLink_whenPublicationIdSet_thenPublicationIdIsInsertedIntoTemplate() {
        final UUID publicationId = UUID.randomUUID();

        final String deepLink = serviceUnderTest.getDeepLink(publicationId);

        assertThat(deepLink).isEqualTo("https://preview.epublication.ch/announcements/" + publicationId);
    }

    @Test
    void getDeepLink_whenPublicationIdNull_thenReturnNull() {
        final String deepLink = serviceUnderTest.getDeepLink(null);

        assertThat(deepLink).isNull();
    }
}
