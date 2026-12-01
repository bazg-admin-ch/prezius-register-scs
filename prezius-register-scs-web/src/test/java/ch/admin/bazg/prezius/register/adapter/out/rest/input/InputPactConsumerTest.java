package ch.admin.bazg.prezius.register.adapter.out.rest.input;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.client.configuration.JeapOAuth2IntegrationTestClientConfiguration;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_KAFKA;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TEST;
import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_KAFKA})
@SpringBootTest(
        properties = {
                "logging.level.au.com.dius.pact=DEBUG"
        }
)
@PactConsumerTest
@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-input-scs")
@MockServerConfig(hostInterface = "localhost", port = "8888")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Import({JeapOAuth2IntegrationTestClientConfiguration.class})
@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
final class InputPactConsumerTest {

    private static final String CONSUMER = "bazg-prezius-register-scs";
    private static final String PROVIDER = "bazg-prezius-input-scs";
    private static final String APPLICATION_ID = "a3b5c7d9-e1f2-4a5b-8c9d-0e1f2a3b4c5d";
    private static final String API_PATH = "/prezius-input/public-api/documents/%s/MARK_IMAGE/files/last";
    private static final byte[] MARK_IMAGE_BYTES = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};

    private final InputRestApiAdapter inputRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private String token;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("application-document")
                .operation("read")
                .build();

        token = jwsBuilderFactory
                .createValidForFixedLongPeriodBuilder("prezius-register-service", JeapAuthenticationContext.SYS)
                .withUserRoles(semanticApplicationRole)
                .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    private V4Pact getMarkImage(final PactBuilder builder) {
        final String path = API_PATH.formatted(APPLICATION_ID);
        return builder
                .given("A mark image exists for application %s".formatted(APPLICATION_ID))
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                        .withRequest(httpRequestBuilder -> httpRequestBuilder
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .method(HttpMethod.GET.name())
                                .path(path))
                        .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                .status(200)
                                .header("content-type", "image/png")
                                .body(MARK_IMAGE_BYTES, "image/png")
                        )
                ).toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getMarkImage")
    void testGetMarkImage() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(token);

        final var markImageFile = inputRestApiAdapter.getMarkImage(UUID.fromString(APPLICATION_ID));

        assertThat(markImageFile.content()).isEqualTo(MARK_IMAGE_BYTES);
        assertThat(markImageFile.contentType()).isEqualTo("image/png");
    }
}
