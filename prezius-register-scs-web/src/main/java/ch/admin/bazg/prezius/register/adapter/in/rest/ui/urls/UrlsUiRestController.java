package ch.admin.bazg.prezius.register.adapter.in.rest.ui.urls;

import ch.admin.bazg.prezius.register.api.ui.api.UrlsApi;
import ch.admin.bazg.prezius.register.api.ui.model.ServiceUrlsResponseDto;
import ch.admin.bazg.prezius.register.properties.PreziusServicesUrlProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class UrlsUiRestController implements UrlsApi {
    private final PreziusServicesUrlProperties preziusServicesUrlProperties;

    @Override
    public ResponseEntity<ServiceUrlsResponseDto> getServiceUrls() {
        final ServiceUrlsResponseDto response = ServiceUrlsResponseDto.builder()
                                                                      .preziusAnalysisServiceBaseUrl(preziusServicesUrlProperties.analysisServiceRootUrl().toString())
                                                                      .preziusBillingServiceBaseUrl(preziusServicesUrlProperties.billingServiceRootUrl().toString())
                                                                      .preziusReportingServiceBaseUrl(preziusServicesUrlProperties.reportingServiceRootUrl().toString())
                                                                      .preziusApplicationBaseUrl(preziusServicesUrlProperties.applicationServiceRootUrl().toString())
                                                                      .preziusBusinessPartnerMatchingBaseUrl(preziusServicesUrlProperties.matchmakingServiceRootUrl().toString())
                                                                      .preziusOrderServiceBaseUrl(preziusServicesUrlProperties.orderServiceRootUrl().toString())
                                                                      .preziusAuditServiceBaseUrl(preziusServicesUrlProperties.auditServiceRootUrl().toString())
                                                                      .preziusInputServiceBaseUrl(preziusServicesUrlProperties.inputServiceRootUrl().toString())
                                                                      .build();
        return ResponseEntity.ok(response);
    }
}