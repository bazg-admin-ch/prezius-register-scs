package ch.admin.bazg.prezius.register.adapter.in.rest.ui.featureflag;


import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import ch.admin.bit.jeap.security.test.resource.configuration.JeapOAuth2IntegrationTestResourceConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Import({JeapOAuth2IntegrationTestResourceConfiguration.class})
class FeatureFlagsUiRestControllerIT extends ITBase {

    private static final String BASE_URL = "/ui-api/features";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getFeatures_whenAuthenticated_thenReturnStatusOK() {
        final var authentication = JeapAuthenticationTestTokenBuilder.create().build();

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL).with(authentication(authentication)))
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });
    }

    @Test
    void getFeatures_whenNotAuthenticated_thenReturnStatus401() {
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(BASE_URL))
                        .andExpect(status().isUnauthorized())
                        .andReturn().getResponse();
        });
    }

}
