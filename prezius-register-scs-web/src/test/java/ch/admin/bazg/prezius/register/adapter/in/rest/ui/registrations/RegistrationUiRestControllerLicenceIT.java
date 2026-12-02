package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.TestFileUtils;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetLicenceRegistrationQuery;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class RegistrationUiRestControllerLicenceIT extends ITBase {
    private static final UUID LICENCE_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");
    private static final UUID MARK_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final LocalDate REGISTERED_ON = LocalDate.of(2026, 1, 10);

    @Autowired
    private MockMvc controllerUnderTest;

    @MockitoBean
    private GetLicenceRegistrationQuery query;

    @ParameterizedTest
    @CsvSource({"Rolex, , , Rolex", ", Jean Pierre, Du Pont, Jean Pierre Du Pont"})
    void givenCompanyOrPersonOwner_whenReadingIndividualLicence_thenReturnExactSharedResponse(
            final String companyName, final String firstName, final String lastName, final String expectedName) throws Exception {
        final var partner = OnboardedBusinessPartnerGenerator.generate(
                b -> b.companyName(companyName).personFirstName(firstName).personLastName(lastName));
        when(query.get(LICENCE_ID)).thenReturn(licenceDetail(partner));
        final var employee = JeapAuthenticationTestTokenBuilder.create().withUserRoles("prezius_@marklicence-registration_#update").build();
        final String expectedResponse = TestFileUtils.readResponseBody("get-licence-registration-actions.json")
                .replace("\"Rolex\"", "\"" + expectedName + "\"");

        controllerUnderTest.perform(get("/ui-api/licence-registrations/" + LICENCE_ID).with(authentication(employee)))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse, JsonCompareMode.STRICT));

        verify(query).get(LICENCE_ID);
    }

    @Test
    void getLicenceRegistration_whenPublicUserRequestsMissingLicence_thenReturnNotFound() throws Exception {
        when(query.get(LICENCE_ID)).thenThrow(new RegistrationNotFoundException(LICENCE_ID));

        controllerUnderTest.perform(get("/ui-api/licence-registrations/" + LICENCE_ID)).andExpect(status().isNotFound());

        verify(query).get(LICENCE_ID);
    }

    @Test
    void getLicenceRegistration_whenIdIsInvalid_thenRejectWithoutCallingQuery() throws Exception {
        controllerUnderTest.perform(get("/ui-api/licence-registrations/not-a-uuid")).andExpect(status().isBadRequest());

        verifyNoInteractions(query);
    }

    private GetLicenceRegistrationQuery.Output licenceDetail(final OnboardedBusinessPartner partner) throws IllegalAccessException {
        final var licence = RegistrationGenerator.generateAsLicence(b -> b.businessPartner(partner).shabSequenceNumber(1)
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE).registeredOn(REGISTERED_ON).expiresOn(REGISTERED_ON.plusYears(20)));
        final var mark = RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).shabSequenceNumber(1)
                .markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence).registeredOn(REGISTERED_ON));
        FieldUtils.writeField(licence, "id", LICENCE_ID, true);
        FieldUtils.writeField(mark, "id", MARK_ID, true);
        final var actions = List.of(
                new RegistrationAction(RegistrationAction.Kind.MANAGE_DOCUMENTS, "i18n.detailview.action.manageDocuments", LICENCE_ID, null),
                new RegistrationAction(RegistrationAction.Kind.DEACTIVATE, "i18n.detailview.action.deactivation", LICENCE_ID, null));
        return new GetLicenceRegistrationQuery.Output(actions, licence, partner,
                List.of(RegistrationChangeLogGenerator.generate(b -> b.registration(licence).changedOn(REGISTERED_ON))), RegistrationStatus.ACTIVE,
                List.of(new GetLicenceRegistrationQuery.ContainerMarkRegistrationOutput(mark, partner.getName(), URI.create("https://register.example/mark.png"))),
                new GetLicenceRegistrationQuery.DeepLinkMapOutput("pdf-de", "pdf-fr", "pdf-it", "pdf-en"),
                "https://documents.example/PMIL-000001", null, null, true, null, null, true, null, null);
    }
}
