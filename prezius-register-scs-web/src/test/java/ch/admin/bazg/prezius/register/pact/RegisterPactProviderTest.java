package ch.admin.bazg.prezius.register.pact;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.AllowOverridePactUrl;
import au.com.dius.pact.provider.junitsupport.IgnoreNoPactsToVerify;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.StorageHelper;
import ch.admin.bit.jeap.security.test.jws.JwsBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.UUID;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_KAFKA;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TEST;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {
                "jeap.security.oauth2.resourceserver.authorization-server.issuer=" + JwsBuilder.DEFAULT_ISSUER,
                "jeap.security.oauth2.resourceserver.authorization-server.jwk-set-uri=http://localhost:8081/prezius-register/.well-known/jwks.json"
        }
)
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_KAFKA, MOCK_JEAPRESTCLIENT})
@Provider("bazg-prezius-register-scs")
@PactBroker(enablePendingPacts = "true", providerBranch = "master")
@AllowOverridePactUrl // Allow externally specified pact url to override other consumer version selectors.
@IgnoreNoPactsToVerify // For providers that do not yet or no longer have a consumer. Remove annotation when at least one consumer pact is expected to be available.
@TestExecutionListeners(value = {TrustStorePropertyListener.class}, mergeMode = TestExecutionListeners.MergeMode.MERGE_WITH_DEFAULTS)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Sql(scripts = {"/cleanup.sql"}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class RegisterPactProviderTest {
    private static final UUID REGISTRATION_ID = UUID.fromString("c24b0d48-b159-4c8a-8b18-ede81cee3752");
    private static final UUID UNMATCHED_LEGACY_OWNER_ID = UUID.fromString("93040300-e8c8-450e-862f-6bb84307995a");

    @Autowired
    private StorageHelper storageHelper;

    @BeforeEach
    void setUp(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.setTarget(new HttpTestTarget("localhost", 8081, "/"));
        }
    }

    // This will verify this provider against all the pacts defined in the pact broker for this provider
    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void testPacts(final PactVerificationContext context) {
        // If there are no pacts there will be no context.
        if (context != null) {
            context.verifyInteraction();
        }
    }

    // Some (most) interactions need the provider to be in a certain state for a successful test of the interaction. For each
    // such provider state a method needs to be provided that puts the provider in the required state. The state names defined
    // here and the state names used by the consumers in their interaction specifications must match, obviously.

    @State("A markRegistration with id c24b0d48-b159-4c8a-8b18-ede81cee3752 is present")
    void anMarkRegistrationIsPresent() throws IllegalAccessException {
        saveBusinessPartnerAndMarkRegistration();
    }

    @State("An unmatched LegacyOwner with id 93040300-e8c8-450e-862f-6bb84307995a is present")
    void anUnmatchedLegacyOwnerIsPresent() throws IllegalAccessException {
        saveUnmatchedLegacyOwner();
    }

    @State("A RegistrationResponse matching its id a523cbc6-bf32-435d-8771-42f377123831")
    void aRegistrationResponseIsPresent() throws IllegalAccessException {
        saveRegistration();
    }

    // Keep the old state names for published pacts; their response IDs use UUID matchers.
    @State({"A MarkDescriptor is present", "A MarkDescriptor with id 1d469f8f-8063-4603-b46d-7a90dc5f673c is present"})
    void aMarkDescriptorIsPresent() {
        saveMarkDescriptor();
    }

    @State({"A MarkFrame is present", "A MarkFrame with id 6f1c2a54-3b7e-4d0a-9c1e-5a8d2b7e4f10 is present"})
    void aMarkFrameIsPresent() {
        saveMarkFrame();
    }

    void saveMarkDescriptor() {
        final MarkDescriptor markDescriptor = MarkDescriptorGenerator.generate(
                b -> b.id(null).translatedDescription(TranslatedDescription.builder()
                                                                  .descriptionDe("Baum")
                                                                  .descriptionFr("arbre")
                                                                  .descriptionIt("albero")
                                                                  .descriptionEn("tree")
                                                                  .build()));
        storageHelper.store(markDescriptor);
    }

    void saveMarkFrame() {
        final MarkFrame markFrame = MarkFrameGenerator.generate(
                b -> b.id(null).translatedDescription(TranslatedDescription.builder()
                                                                  .descriptionDe("rund")
                                                                  .descriptionFr("rond")
                                                                  .descriptionIt("rotondo")
                                                                  .descriptionEn("round")
                                                                  .build()));
        storageHelper.store(markFrame);
    }

    @SuppressWarnings("unused")
    void saveRegistration() throws IllegalAccessException {
        final var businessPartnerId = "4654544100";
        final var onboardedBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId).companyName("Test BP")));
        final MarkRegistration markRegistration = RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(123)
                        .businessPartner(onboardedBusinessPartner)
                        .registeredOn(LocalDate.of(2026, 1, 14)));
        FieldUtils.writeField(markRegistration, "id", UUID.fromString("a523cbc6-bf32-435d-8771-42f377123831".toUpperCase()), true);
        storageHelper.store(markRegistration);
    }

    @SuppressWarnings("unused")
    void saveBusinessPartnerAndMarkRegistration() throws IllegalAccessException {
        final var businessPartnerId = "46545444";
        final var onboardedBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id(businessPartnerId).companyName("Test BP")));
        final MarkRegistration markRegistration = RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(368)
                        .businessPartner(onboardedBusinessPartner)
                        .registeredOn(LocalDate.of(2025, 6, 1))
                        .lastRenewalOn(LocalDate.of(2025, 6, 1)));
        FieldUtils.writeField(markRegistration, "id", REGISTRATION_ID, true);
        storageHelper.store(markRegistration);
    }

    void saveUnmatchedLegacyOwner() throws IllegalAccessException {
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo
                .name("John Doe")
                .addressStreet1("Baker Street")
                .addressStreet2("221B")
                .addressStreet3("")
                .addressCity("London")
                .addressCountry("United Kingdom")
                .legacySequenceNumber(12345L)
                .matchedBusinessPartner(null));
        FieldUtils.writeField(legacyOwner, "id", UNMATCHED_LEGACY_OWNER_ID, true);
        storageHelper.store(legacyOwner);
    }
}
