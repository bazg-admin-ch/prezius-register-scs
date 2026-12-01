package ch.admin.bazg.prezius.register.application.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class GenerateDocumentsDeepLinkService {

    private final PdfDeepLinkProperties pdfDeepLinkProperties;

    public String getDossierGroupDeepLink(final String businessId) {
        return UriComponentsBuilder.fromUri(pdfDeepLinkProperties.baseUrl())
                                   .pathSegment("output", "view", "dossiergroup")
                                   .queryParam("groupId", businessId)
                                   .toUriString();
    }

}
