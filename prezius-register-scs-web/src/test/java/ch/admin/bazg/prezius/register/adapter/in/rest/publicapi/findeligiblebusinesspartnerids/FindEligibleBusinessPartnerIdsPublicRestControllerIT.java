package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.findeligiblebusinesspartnerids;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetEligibleBusinessPartnerIdsQuery;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class FindEligibleBusinessPartnerIdsPublicRestControllerIT extends ITBase {

    private static final String API_URL = "/public-api/active-registrations/business-partner-ids";
    private static final SemanticApplicationRole READ_ROLE = SemanticApplicationRole.builder()
                                                                                    .system("prezius")
                                                                                    .resource("registration")
                                                                                    .operation("read")
                                                                                    .build();

    private final MockMvc mockMvc;

    @MockitoBean
    private GetEligibleBusinessPartnerIdsQuery getEligibleBusinessPartnerIdsQuery;

    @Test
    void givenReadRole_whenEligibleBusinessPartnerIdsAreRequested_thenReturnDistinctIds() throws Exception {
        when(getEligibleBusinessPartnerIdsQuery.get(List.of(LicenceType.MELTERS_LICENCE, LicenceType.ASSAYER_LICENCE)))
                .thenReturn(List.of("1234567890", "0987654321"));

        mockMvc.perform(get(API_URL)
                                .param("registrationDetailTypes", "MELTERS_LICENCE,ASSAYER_LICENCE")
                                .with(authentication(authenticationWithReadRole())))
               .andExpect(status().isOk())
               .andExpect(content().json("""
                       ["1234567890", "0987654321"]
                       """));

        verify(getEligibleBusinessPartnerIdsQuery).get(List.of(LicenceType.MELTERS_LICENCE, LicenceType.ASSAYER_LICENCE));
    }

    @Test
    void givenReadRole_whenRegistrationDetailTypesAreMissing_thenReturnBadRequest() throws Exception {
        mockMvc.perform(get(API_URL).with(authentication(authenticationWithReadRole())))
               .andExpect(status().isBadRequest());
    }

    @Test
    void givenReadRole_whenRegistrationDetailTypeIsInvalid_thenReturnBadRequest() throws Exception {
        mockMvc.perform(get(API_URL)
                                .param("registrationDetailTypes", "UNKNOWN")
                                .with(authentication(authenticationWithReadRole())))
               .andExpect(status().isBadRequest());
    }

    @Test
    void givenMissingReadRole_whenEligibleBusinessPartnerIdsAreRequested_thenReturnForbidden() throws Exception {
        final JeapAuthenticationToken authentication = JeapAuthenticationTestTokenBuilder.create()
                                                                                           .withUserRoles(SemanticApplicationRole.builder()
                                                                                                                                  .system("prezius")
                                                                                                                                  .resource("registration")
                                                                                                                                  .operation("write")
                                                                                                                                  .build())
                                                                                           .build();

        mockMvc.perform(get(API_URL)
                                .param("registrationDetailTypes", "MELTERS_LICENCE")
                                .with(authentication(authentication)))
               .andExpect(status().isForbidden());

        verify(getEligibleBusinessPartnerIdsQuery, never()).get(any());
    }

    private JeapAuthenticationToken authenticationWithReadRole() {
        return JeapAuthenticationTestTokenBuilder.create().withUserRoles(READ_ROLE).build();
    }
}
