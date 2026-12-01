package ch.admin.bazg.prezius.register.adapter.in.frontendconfig;

import ch.admin.bazg.prezius.register.common.ITBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetFrontendConfigurationRestAdapterIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getConfiguration_whenRequestIsValid_thenReturnStatusOK() {
        final String url = "/ui-api/configuration/auth";

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(url))
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });
    }

    @Test
    void getConfiguration_shouldDisableRedirectUrlCheckForCallbackDetection() {
        final String url = "/ui-api/configuration/auth";

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(url))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.checkRedirectUrlWhenCheckingIfIsCallback").value(false));
        });
    }

    @Test
    void getVersion_whenRequestIsValid_thenReturnStatusOK() {
        final String url = "/ui-api/configuration/version";

        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get(url))
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });
    }

}
