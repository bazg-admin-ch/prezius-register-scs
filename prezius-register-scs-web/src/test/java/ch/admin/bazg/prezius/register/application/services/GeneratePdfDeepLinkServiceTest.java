package ch.admin.bazg.prezius.register.application.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeneratePdfDeepLinkServiceTest {

    @Mock
    PdfDeepLinkProperties pdfDeepLinkProperties;
    @InjectMocks
    GeneratePdfDeepLinkService generatePdfDeepLinkService;

    @Test
    void whenGetDeepLink_thenDocumentIdAndAccessCodeIsAppendedToUrl() {
        when(pdfDeepLinkProperties.baseUrl()).thenReturn(URI.create("https://base-url"));
        final UUID documentId = UUID.randomUUID();
        final String businessId = "some-business-id";

        final String deepLink = generatePdfDeepLinkService.getDeepLink(documentId, businessId);

        assertThat(deepLink).isEqualTo("https://base-url/output/views/accesscode?document-id=" + documentId + "&access-code=" + businessId);
    }

}