package ch.admin.bazg.prezius.register.adapter.out.shab;

import ch.admin.bazg.prezius.register.application.ports.out.FetchMarkImageFromShabPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
class FetchMarkImageFromShabAdapter implements FetchMarkImageFromShabPort {

    @Qualifier("shabRestClient")
    private final RestClient restClient;

    @Override
    public MarkImageFile fetchImage(final String imageUrl) {
        log.info("Fetching mark image from SHAB: {}", imageUrl);

        final var response = restClient
                .get()
                .uri(imageUrl)
                .retrieve()
                .toEntity(byte[].class);

        final var contentType = Objects.requireNonNullElse(
                response.getHeaders().getContentType(), MediaType.IMAGE_PNG).toString();
        final byte[] body = Objects.requireNonNull(response.getBody(), "SHAB image response body is null");

        log.info("Successfully fetched mark image from SHAB: {}", imageUrl);
        return new MarkImageFile(body, contentType);
    }
}
