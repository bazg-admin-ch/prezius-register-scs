package ch.admin.bazg.prezius.register.adapter.in.rest.ui.markregistration;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorToMarkRegistrationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class MarkAttributesUiRestControllerDescriptorsIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetMarkDescriptorPort getMarkDescriptorPort;
    @MockitoBean
    private StoreMarkDescriptorPort ignore1;
    @MockitoBean
    private StoreMarkDescriptorToMarkRegistrationPort ignore2;

    @Test
    void whenCalled_thenReturnList() {
        final String expectedResponseBody = """
                [
                    {
                    "id": "1d469f8f-8063-4603-b46d-7a90dc5f673c",
                    "de": "de123",
                    "en": "en456",
                    "fr": "fr789",
                    "it": "it012"
                    }
                ]
                """;
        final var markDescriptor = MarkDescriptorGenerator.generate(
                b -> b
                        .id(UUID.fromString("1d469f8f-8063-4603-b46d-7a90dc5f673c"))
                        .translatedDescription(TranslatedDescription.builder()
                                .descriptionDe("de123")
                                .descriptionEn("en456")
                                .descriptionFr("fr789")
                                .descriptionIt("it012")
                                .build())
        );
        when(getMarkDescriptorPort.getAll()).thenReturn(List.of(markDescriptor));
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-descriptors"))
                    .andExpect(status().isOk())
                    .andExpect(content().json(expectedResponseBody));
        });
    }

}