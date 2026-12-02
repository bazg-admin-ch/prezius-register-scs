package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.getregistration;

import ch.admin.bazg.prezius.register.TestFileUtils;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class GetRegistrationPublicRestControllerIT extends ITBase {

    private static final SemanticApplicationRole PREZIUS_READ_ROLE = SemanticApplicationRole.builder()
                                                                                            .system("prezius")
                                                                                            .resource("registration")
                                                                                            .operation("read")
                                                                                            .build();
    private static final String API_URL = "/public-api/registrations/%s";

    private final MockMvc mockMvc;

    @MockitoBean
    private GetRegistrationQuery getRegistrationQuery;

    @ParameterizedTest
    @CsvSource({"Test Company, , , Test Company", ", Jean Pierre, Du Pont, Jean Pierre Du Pont"})
    void givenCompanyOrPersonOwner_whenReadingRegistration_thenReturnExpectedPartnerName(
            final String companyName, final String firstName, final String lastName, final String expectedName) throws IllegalAccessException {
        final Registration registration = RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(12345L)
                        .registeredOn(LocalDate.of(2023, 5, 15))
                        .markImageSourceRegistrationId(UUID.fromString("75cfd4a5-d628-4c0c-98af-c25aaf6cacd1")));
        final BusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(
                b -> b
                        .companyName(companyName)
                        .personFirstName(firstName)
                        .personLastName(lastName)
                        .addressStreet("Test Street")
                        .addressNumber("5c")
                        .addressZipCode("3014")
                        .addressCity("Bern"));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                businessPartner,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");
        final var apiUrl = API_URL.formatted(registration.getId());
        final String expectedResponseBody = TestFileUtils.readResponseBody("get-registration-public.json")
                .replace("\"Test Company\"", "\"" + expectedName + "\"");
        FieldUtils.writeField(registration, "id", UUID.fromString("1d469f8f-8063-4603-b46d-7a90dc5f673c"), true);

        when(getRegistrationQuery.get(any())).thenReturn(output);

        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(PREZIUS_READ_ROLE);
        assertDoesNotThrow(() -> {

            mockMvc.perform(get(apiUrl)
                                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                                    .with(authentication(authentication)))
                   .andExpect(status().isOk())
                   .andExpect(content().json(expectedResponseBody))
                   .andExpect(content().json("""
                                                     {
                                                     "documentIdEn": "%s",
                                                     "documentIdDe":"%s",
                                                     "documentIdFr": "%s",
                                                     "documentIdIt":"%s"
                                                     }
                                                     """.formatted(registration.getPdfDocumentId().getEn(),
                                                                   registration.getPdfDocumentId().getDe(),
                                                                   registration.getPdfDocumentId().getFr(),
                                                                   registration.getPdfDocumentId().getIt()
                                                                  )))
            ;

        });


    }

    @Test
    void whenNotFoundExceptionIsThrown_thenReturnNotFound() {
        final var registrationId = UUID.randomUUID();
        final var apiUrl = API_URL.formatted(registrationId);
        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(PREZIUS_READ_ROLE);
        when(getRegistrationQuery.get(registrationId)).thenThrow(new RegistrationNotFoundException(registrationId));

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(apiUrl).with(authentication(authentication)))
                        .andExpect(status().isNotFound())
                        .andReturn().getResponse();
        });
    }

    @Test
    void whenCalledWithInvalidRole_thenReturnForbidden() {
        final var apiUrl = API_URL.formatted(UUID.randomUUID());
        final var testRole = SemanticApplicationRole.builder()
                                                    .system("prezius")
                                                    .resource("registration")
                                                    .operation("test")
                                                    .build();

        final JeapAuthenticationToken authentication = createAuthenticationForUserRoles(testRole);
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(apiUrl).with(authentication(authentication)))
                        .andExpect(status().isForbidden())
                        .andReturn().getResponse();
        });
    }

    @Test
    void whenCalledWithBusinessPartnerRole_thenReturnForbidden() {
        final var apiUrl = API_URL.formatted(UUID.randomUUID());

        final JeapAuthenticationToken authentication = createAuthenticationForBPRoles(PREZIUS_READ_ROLE);
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(apiUrl).with(authentication(authentication)))
                        .andExpect(status().isForbidden())
                        .andReturn().getResponse();
        });
    }

    private JeapAuthenticationToken createAuthenticationForUserRoles(final SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(userroles).build();
    }

    private JeapAuthenticationToken createAuthenticationForBPRoles(final SemanticApplicationRole... userroles) {
        return JeapAuthenticationTestTokenBuilder.create().withBusinessPartnerRoles("1000131417", userroles).build();
    }
}
