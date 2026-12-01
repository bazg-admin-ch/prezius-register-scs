package ch.admin.bazg.prezius.register.application.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GeneratePdfDeepLinkService {

    private final PdfDeepLinkProperties pdfDeepLinkProperties;

    public String getDeepLink(final UUID documentId, final String businessId) {
        return UriComponentsBuilder.fromUri(pdfDeepLinkProperties.baseUrl())
                                   .pathSegment("output", "views", "accesscode")
                                   .queryParam("document-id", documentId)
                                   .queryParam("access-code", businessId)
                                   .toUriString();
    }

}
