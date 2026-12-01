package ch.admin.bazg.prezius.register.adapter.out.shab;

import ch.admin.bazg.prezius.register.application.RegistrationImageProperties;
import ch.admin.bazg.prezius.register.application.services.RegistrationImageUrlService;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import ch.admin.bazg.prezius.register.properties.ApplicationUrlProperties;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.togglz.core.context.FeatureContext;

import java.net.URI;

import static ch.admin.bazg.prezius.common.domain.register.MarkType.MELTERS_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.RESPONSIBILITY_MARK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class FetchMarkImageFromShabAdapterTest {

    private static final String SHAB_IMAGE_URL_TEMPLATE = "http://shab-mock/static/marken/%s.png";
    private static final long SEQUENCE_NUMBER = 100042L;
    private MockRestServiceServer shabServer;
    private RegistrationImageUrlService imageUrlService;

    @BeforeAll
    static void setup() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
    }

    @AfterAll
    static void cleanup() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
    }

    @Test
    void given_imageAvailableInShab_when_fetchImage_then_returnMarkImageFile() {
        final var imageBytes = new byte[]{1, 2, 3, 4, 5};
        final var adapter = buildAdapter();
        final var imageUrl = imageUrlService.generateImageUrl(SEQUENCE_NUMBER, RESPONSIBILITY_MARK);

        shabServer.expect(requestTo("http://shab-mock/static/marken/pv100042.png"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(imageBytes, MediaType.IMAGE_PNG));

        final MarkImageFile result = adapter.fetchImage(imageUrl);

        assertThat(result.content()).isEqualTo(imageBytes);
        assertThat(result.contentType()).isEqualTo("image/png");
        shabServer.verify();
    }

    @Test
    void given_imageAvailableInShab_when_fetchImage_then_preserveContentType() {
        final var imageBytes = new byte[]{10, 20, 30};
        final var adapter = buildAdapter();
        final var imageUrl = imageUrlService.generateImageUrl(SEQUENCE_NUMBER, MELTERS_MARK);

        shabServer.expect(requestTo("http://shab-mock/static/marken/ps100042.png"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(imageBytes, MediaType.IMAGE_JPEG));

        final MarkImageFile result = adapter.fetchImage(imageUrl);

        assertThat(result.contentType()).isEqualTo("image/jpeg");
        shabServer.verify();
    }

    @Test
    void given_imageNotFoundInShab_when_fetchImage_then_throwException() {
        final var adapter = buildAdapter();
        final var imageUrl = imageUrlService.generateImageUrl(SEQUENCE_NUMBER, RESPONSIBILITY_MARK);

        shabServer.expect(requestTo("http://shab-mock/static/marken/pv100042.png"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withResourceNotFound());

        assertThatThrownBy(() -> adapter.fetchImage(imageUrl))
                .isInstanceOf(Exception.class);
        shabServer.verify();
    }

    @Test
    void given_shabUnavailable_when_fetchImage_then_throwException() {
        final var adapter = buildAdapter();
        final var imageUrl = imageUrlService.generateImageUrl(SEQUENCE_NUMBER, RESPONSIBILITY_MARK);

        shabServer.expect(requestTo("http://shab-mock/static/marken/pv100042.png"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.fetchImage(imageUrl))
                .isInstanceOf(Exception.class);
        shabServer.verify();
    }

    private FetchMarkImageFromShabAdapter buildAdapter() {
        final var restClientBuilder = RestClient.builder();
        shabServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        final var properties = new RegistrationImageProperties(SHAB_IMAGE_URL_TEMPLATE, "");
        final var applicationProperties = new ApplicationUrlProperties(URI.create(""));
        imageUrlService = new RegistrationImageUrlService(applicationProperties, properties);
        return new FetchMarkImageFromShabAdapter(restClientBuilder.build());
    }
}
