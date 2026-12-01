package ch.admin.bazg.prezius.register.adapter.out.rest.application;

import ch.admin.bazg.prezius.application.publicapi.client.ApiClient;
import ch.admin.bazg.prezius.application.publicapi.client.api.GetApplicationApi;
import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
class ApplicationApiClientConfig {

    private final JeapOAuth2RestClientBuilderFactory restClientBuilderFactory;
    private final ApplicationApiRestProperties applicationApiRestProperties;

    @Bean
    @Profile("!mock-restclient")
    ApiClient applicationApiClient() {
        final String clientId = applicationApiRestProperties.clientId();
        final String apiUrl = applicationApiRestProperties.apiUrl();

        final var requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(5));

        final RestClient restClient = restClientBuilderFactory
                .createForClientRegistryId(clientId)
                .requestFactory(requestFactory)
                .build();
        final var apiClient = new ApiClient(restClient);
        apiClient.setBasePath(apiUrl);
        return apiClient;
    }

    @Bean
    public GetApplicationApi getRegistrationPublicApiApi() {
        return new GetApplicationApi(applicationApiClient());
    }
}
