package ch.admin.bazg.prezius.register.adapter.out.rest.input;

import ch.admin.bazg.prezius.register.application.ports.out.external.GetMarkImageFromInputPort;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Objects;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
class InputRestApiAdapter implements GetMarkImageFromInputPort {

    private static final String DOCUMENT_GROUP = "MARK_IMAGE";

    @Qualifier("preziusInputRestClient")
    private final RestClient restClient;

    @Override
    @Retryable
    public MarkImageFile getMarkImage(final UUID applicationId) {
        log.info("Downloading mark image from prezius-input for application {}", applicationId);
        final var response = restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/public-api/documents/{applicationId}/{documentGroup}/files/last")
                        .build(applicationId, DOCUMENT_GROUP))
                .retrieve()
                .toEntity(byte[].class);

        final var contentType = Objects.requireNonNullElse(
                response.getHeaders().getContentType(), MediaType.APPLICATION_OCTET_STREAM).toString();
        final byte[] body = Objects.requireNonNull(response.getBody(), "Mark image response body is null");

        log.info("Successfully downloaded mark image for application {}", applicationId);
        return new MarkImageFile(body, contentType);
    }
}
