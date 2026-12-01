package ch.admin.bazg.prezius.register.adapter.out.rest.application;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.client.configuration.JeapOAuth2IntegrationTestClientConfiguration;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.ActiveProfiles;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_KAFKA;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TEST;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * This test class specifies this consumer's pact (contracts) for its provider and checks that the consumer can interact successfully with a provider that complies to that pact
 * (consumer tests).
 */

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_KAFKA})
@SpringBootTest(
        properties = {
                "logging.level.au.com.dius.pact=DEBUG"
        }
)
@PactConsumerTest
@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-application-scs")
@MockServerConfig(hostInterface = "localhost", port = "8097")
@Import({JeapOAuth2IntegrationTestClientConfiguration.class})
@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
final class ApplicationServicePactConsumerTest {

    private static final String CONSUMER = "bazg-prezius-register-scs";
    private static final String PROVIDER = "bazg-prezius-application-scs";
    private static final String API_PATH = "/prezius-application/public-api/applications/%s";
    private static final String APPLICATION_ID = "719df86e-eb0f-4d9a-933d-68460e71e9ab";
    private static final String BUSINESS_PARTNER_ID = "test-bp-pact";
    private final static UUID REQUIRED_REGISTRATION_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID FRAME_ID = UUID.fromString("6f1c2a54-3b7e-4d0a-9c1e-5a8d2b7e4f10");
    private static final UUID FIRST_DESCRIPTOR_ID = UUID.fromString("1d469f8f-8063-4603-b46d-7a90dc5f673c");
    private static final UUID SECOND_DESCRIPTOR_ID = UUID.fromString("d7a16050-260e-4f49-a541-5d5f788826be");

    @Autowired
    private ApplicationServicePublicRestApiAdapter applicationServicePublicRestApiAdapter;
    @Autowired
    private MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private String token;
    private String date;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("application")
                .operation("read")
                .build();

        token = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-register-scs", JeapAuthenticationContext.SYS)
                .withUserRoles(semanticApplicationRole)
                .build().serialize();

        date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    private V4Pact getApplicationById(final PactBuilder builder) {
        return applicationPact(builder, false);
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    private V4Pact getApplicationWithMarkAttributes(final PactBuilder builder) {
        return applicationPact(builder, true);
    }

    private V4Pact applicationPact(final PactBuilder builder, final boolean withMarkAttributes) {
        final String path = API_PATH.formatted(APPLICATION_ID);
        final var responseBody = new PactDslJsonBody()
                .stringType("businessPartnerId", BUSINESS_PARTNER_ID)
                .stringType("registrationDetailType", "RESPONSIBILITY_MARK")
                .stringType("status", "APPROVED")
                .stringType("submittedAt", date)
                .uuid("subjectRegistrationId", UUID.fromString("00000000-0000-0000-0000-000000000099"))
                .uuid("requiredRegistrationId", REQUIRED_REGISTRATION_ID);
        if (withMarkAttributes) {
            responseBody.stringType("charactersCombination", "AB").stringType("numbersCombination", "0012");
            responseBody.array("markFrameIds").uuid(FRAME_ID.toString()).closeArray();
            responseBody.array("markDescriptorIds").uuid(FIRST_DESCRIPTOR_ID.toString()).uuid(SECOND_DESCRIPTOR_ID.toString()).closeArray();
        } else {
            responseBody.nullValue("charactersCombination").nullValue("numbersCombination");
            responseBody.array("markFrameIds").closeArray();
            responseBody.array("markDescriptorIds").closeArray();
        }
        final var providerState = withMarkAttributes
                ? "An approved responsibility mark application with mark attributes exists with id %s"
                : "An approved responsibility mark application exists with id %s";
        return builder
            .given(providerState.formatted(APPLICATION_ID))
            .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                .withRequest(httpRequestBuilder -> httpRequestBuilder
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .method(HttpMethod.GET.name())
                    .path(path))
                .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                    .status(200)
                    .header("content-type", "application/json")
                    .body(responseBody)
                )
        ).toPact();
    }

    @Test
    @PactTestFor(providerName = PROVIDER, pactMethod = "getApplicationWithMarkAttributes")
    void givenApprovedApplicationWithAttributes_whenGettingApplication_thenReturnsPopulatedAttributes() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(token);

        final var application = applicationServicePublicRestApiAdapter.getById(UUID.fromString(APPLICATION_ID));

        assertThat(application.id()).isEqualTo(UUID.fromString(APPLICATION_ID));
        assertThat(application.charactersCombination()).isEqualTo("AB");
        assertThat(application.numbersCombination()).isEqualTo("0012");
        assertThat(application.markFrameIds()).containsExactly(FRAME_ID);
        assertThat(application.markDescriptorIds()).containsExactly(FIRST_DESCRIPTOR_ID, SECOND_DESCRIPTOR_ID);
    }

    @Test
    @PactTestFor(providerName = PROVIDER, pactMethod = "getApplicationById")
    void testGetApplicationById() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(token);

        final var application = applicationServicePublicRestApiAdapter.getById(UUID.fromString(APPLICATION_ID));

        assertThat(application.businessPartnerId()).isEqualTo(BUSINESS_PARTNER_ID);
        assertThat(application.registrationDetailType()).isEqualTo(MarkType.RESPONSIBILITY_MARK);
        assertThat(application.submittedAt()).isEqualTo(date);
        assertThat(application.subjectRegistrationId()).isEqualTo(UUID.fromString("00000000-0000-0000-0000-000000000099"));
        assertThat(application.requiredRegistrationId()).isEqualTo(REQUIRED_REGISTRATION_ID);
        assertThat(application.charactersCombination()).isNull();
        assertThat(application.numbersCombination()).isNull();
        assertThat(application.markFrameIds()).isEmpty();
        assertThat(application.markDescriptorIds()).isEmpty();
    }
}
