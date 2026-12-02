package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.TestFileUtils;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkRegistrationQuery;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.util.Pair;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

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
class RegistrationUiRestControllerMarkIT extends ITBase {
    private static final UUID MARK_ID = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID LICENCE_ID = UUID.fromString("22222222-2222-4222-8222-222222222222");
    private static final LocalDate REGISTERED_ON = LocalDate.of(2026, 1, 10);

    @Autowired
    private MockMvc controllerUnderTest;

    @MockitoBean
    private GetMarkRegistrationQuery query;

    @ParameterizedTest
    @CsvSource({"Rolex, , , Rolex", ", Jean Pierre, Du Pont, Jean Pierre Du Pont"})
    void givenCompanyOrPersonOwner_whenReadingLastIndividualMark_thenReturnExactSharedResponse(
            final String companyName, final String firstName, final String lastName, final String expectedName) throws Exception {
        final var partner = OnboardedBusinessPartnerGenerator.generate(
                b -> b.companyName(companyName).personFirstName(firstName).personLastName(lastName));
        when(query.get(MARK_ID)).thenReturn(markDetail(partner));
        final var owner = JeapAuthenticationTestTokenBuilder.create()
                .withBusinessPartnerRoles("1234567890", "prezius_@registration_#read").build();
        final String expectedResponse = TestFileUtils.readResponseBody("get-mark-registration-actions.json")
                .replace("\"Rolex\"", "\"" + expectedName + "\"");

        controllerUnderTest.perform(get("/ui-api/mark-registrations/" + MARK_ID).with(authentication(owner)))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedResponse, JsonCompareMode.STRICT));

        verify(query).get(MARK_ID);
    }

    @Test
    void getMarkRegistration_whenPublicUserRequestsMissingMark_thenReturnNotFound() throws Exception {
        when(query.get(MARK_ID)).thenThrow(new RegistrationNotFoundException(MARK_ID));

        controllerUnderTest.perform(get("/ui-api/mark-registrations/" + MARK_ID)).andExpect(status().isNotFound());

        verify(query).get(MARK_ID);
    }

    @Test
    void getMarkRegistration_whenIdIsInvalid_thenRejectWithoutCallingQuery() throws Exception {
        controllerUnderTest.perform(get("/ui-api/mark-registrations/not-a-uuid")).andExpect(status().isBadRequest());

        verifyNoInteractions(query);
    }

    private GetMarkRegistrationQuery.Output markDetail(final OnboardedBusinessPartner partner) throws IllegalAccessException {
        final var licence = RegistrationGenerator.generateAsLicence(b -> b.businessPartner(partner).shabSequenceNumber(1)
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE).registeredOn(REGISTERED_ON));
        final var mark = RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).shabSequenceNumber(1)
                .markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence).registeredOn(REGISTERED_ON).expiresOn(REGISTERED_ON.plusYears(20)));
        final var frame = MarkFrameGenerator.generate();
        final var descriptor = MarkDescriptorGenerator.generate();
        FieldUtils.writeField(mark, "id", MARK_ID, true);
        FieldUtils.writeField(licence, "id", LICENCE_ID, true);
        FieldUtils.writeField(frame, "id", UUID.fromString("33333333-3333-4333-8333-333333333333"), true);
        FieldUtils.writeField(descriptor, "id", UUID.fromString("44444444-4444-4444-8444-444444444444"), true);
        final var actions = List.of(
                new RegistrationAction(RegistrationAction.Kind.RETRIEVE_DOCUMENTS, "i18n.detailview.documents.deeplink", MARK_ID, null),
                new RegistrationAction(RegistrationAction.Kind.SWITCH_TO_LICENCE, "i18n.detailview.action.renewal", LICENCE_ID,
                        new RegistrationAction.Dialog("i18n.detailview.renewal.modal.title", "i18n.detailview.renewal.modal.infoText",
                                "i18n.detailview.renewal.modal.infoText2", "i18n.detailview.renewal.modal.switchToLicence")),
                new RegistrationAction(RegistrationAction.Kind.SWITCH_TO_LICENCE, "i18n.detailview.action.deletion", LICENCE_ID,
                        new RegistrationAction.Dialog("i18n.detailview.deletion.modal.title", "i18n.detailview.deletion.modal.switchToLicence.meltersMark.infoText",
                                "i18n.detailview.deletion.modal.switchToLicence.meltersMark.infoText2", "i18n.detailview.deletion.modal.switchToLicence.confirm")));
        return new GetMarkRegistrationQuery.Output(actions, mark, partner, "https://register.example/mark.png", List.of(frame), List.of(descriptor),
                List.of(RegistrationChangeLogGenerator.generate(b -> b.registration(mark).changedOn(REGISTERED_ON))), RegistrationStatus.ACTIVE,
                Pair.of(licence, partner.getName()), new GetMarkRegistrationQuery.DeepLinkMapOutput("pdf-de", "pdf-fr", "pdf-it", "pdf-en"),
                "https://documents.example/PMIM-000001", null, null, false, BlockReason.MIN_MARKS_GUARD, LICENCE_ID, false, BlockReason.RENEWAL_VIA_LICENCE, LICENCE_ID);
    }
}
