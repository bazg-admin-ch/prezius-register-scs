package ch.admin.bazg.prezius.register.adapter.out.rest.input;

import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

class InputRestApiAdapterTest {

    private static final String BASE_URL = "http://localhost:8086/prezius-input";
    private static final UUID APPLICATION_ID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");

    @Test
    void shouldDownloadMarkImageWithCorrectUrlAndReturnFile() {
        final var restClientBuilder = RestClient.builder().baseUrl(BASE_URL);
        final var mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        final var imageBytes = new byte[]{1, 2, 3, 4, 5};

        mockServer.expect(requestTo(BASE_URL + "/public-api/documents/" + APPLICATION_ID + "/MARK_IMAGE/files/last"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(imageBytes, MediaType.IMAGE_PNG));

        final var adapter = new InputRestApiAdapter(restClientBuilder.build());

        final MarkImageFile result = adapter.getMarkImage(APPLICATION_ID);

        assertThat(result.content()).isEqualTo(imageBytes);
        assertThat(result.contentType()).isEqualTo("image/png");
        mockServer.verify();
    }

    @Test
    void shouldPreserveContentTypeFromResponse() {
        final var restClientBuilder = RestClient.builder().baseUrl(BASE_URL);
        final var mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();
        final var imageBytes = new byte[]{10, 20, 30};

        mockServer.expect(requestTo(BASE_URL + "/public-api/documents/" + APPLICATION_ID + "/MARK_IMAGE/files/last"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(imageBytes, MediaType.IMAGE_JPEG));

        final var adapter = new InputRestApiAdapter(restClientBuilder.build());

        final MarkImageFile result = adapter.getMarkImage(APPLICATION_ID);

        assertThat(result.contentType()).isEqualTo("image/jpeg");
        mockServer.verify();
    }

    @Test
    void shouldPropagateExceptionWhenServerFails() {
        final var restClientBuilder = RestClient.builder().baseUrl(BASE_URL);
        final var mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();

        mockServer.expect(requestTo(BASE_URL + "/public-api/documents/" + APPLICATION_ID + "/MARK_IMAGE/files/last"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        final var adapter = new InputRestApiAdapter(restClientBuilder.build());

        assertThatThrownBy(() -> adapter.getMarkImage(APPLICATION_ID))
                .isInstanceOf(Exception.class);
        mockServer.verify();
    }
}
