package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchMarkRegistrationImagesUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class RegistrationImageUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchMarkRegistrationImagesUseCase searchMarkRegistrationImagesUseCase;

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithoutFilterAndSort_thenUseCaseIsCalledWithRightParameters() {
        mockSearchMarkRegistrationImagesUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images"))
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .limit(50)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithLimitOver250_thenBadRequest() {
        mockSearchMarkRegistrationImagesUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images?limit=251"))
                        .andExpect(status().isBadRequest())
                        .andReturn().getResponse();
        });

        verify(this.searchMarkRegistrationImagesUseCase, never()).search(any());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithoutFilterAndWithWrongSort_thenUseCaseIsCalledWithSortNull() {
        mockSearchMarkRegistrationImagesUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("limit", "5")
                                         .param("sort", "sorting=id")
                                )
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .limit(5)
                                                                                                         .sortColumn(null)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithoutFilterAndWithEmptySort_thenUseCaseIsCalledWithSortNull() {
        mockSearchMarkRegistrationImagesUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("limit", "5")
                                         .param("sort", "sort=")
                                )
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .limit(5)
                                                                                                         .sortColumn(null)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithFilterAndSortAndOnlyOneDate_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "items":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","imageUrl":"https://www.shab.ch/static/marken/pv24897.png"}],
                "totalHits": 1
                }
                """;
        mockSearchMarkRegistrationImagesUseCase();
        final String filter = """
                {
                  "categories": [
                    {"category":"status","items":["INACTIVE"]},
                    {"category":"registeredOn","items":["2025-03-31T22:00:00.000Z"]},
                    {"category":"charactersCombination","items":["abCD"]},
                    {"category":"numbersCombination","items":["4789"]},
                    {"category":"descriptorId","items":["d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"]},
                    {"category":"frameId","items":["961adbd4-7180-49f7-91e4-25f832b18bac"]},
                    {"category":"registrationNumber","items":["45765"]},
                    {"category":"ownerId","items":["BP123"]},
                    {"category":"markTypes","items":["MELTERS_MARK"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("filter", filter)
                                         .param("sort", "sort=registeredOn,desc")
                                         .param("limit", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .registeredOnStartDate(null)
                                                                                                         .registeredOnEndDate(null)
                                                                                                         .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                                         .businessId("45765")
                                                                                                         .owner("BP123")
                                                                                                         .charactersCombination("abCD")
                                                                                                         .numbersCombination("4789")
                                                                                                         .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                                         .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                                         .markTypes(List.of(MarkType.MELTERS_MARK))
                                                                                                         .sortColumn("registeredOn")
                                                                                                         .sortAsc(false)
                                                                                                         .limit(15)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithFilterAndSort_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "items":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","imageUrl":"https://www.shab.ch/static/marken/pv24897.png"}],
                "totalHits": 1
                }
                """;
        mockSearchMarkRegistrationImagesUseCase();
        final String filter = """
                {
                  "categories": [
                    {"category":"status","items":["INACTIVE"]},
                    {"category":"registeredOn","items":["2025-03-31T22:00:00.000Z","2025-04-08T22:00:00.000Z"]},
                    {"category":"charactersCombination","items":["abCD"]},
                    {"category":"numbersCombination","items":["4789"]},
                    {"category":"descriptorId","items":["d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"]},
                    {"category":"frameId","items":["961adbd4-7180-49f7-91e4-25f832b18bac"]},
                    {"category":"registrationNumber","items":["45765"]},
                    {"category":"ownerId","items":["BP123"]},
                    {"category":"markTypes","items":["MELTERS_MARK"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("filter", filter)
                                         .param("sort", "sort=registeredOn,desc")
                                         .param("limit", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .registeredOnStartDate(LocalDate.of(2025, 4, 1))
                                                                                                         .registeredOnEndDate(LocalDate.of(2025, 4, 9))
                                                                                                         .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                                         .businessId("45765")
                                                                                                         .owner("BP123")
                                                                                                         .charactersCombination("abCD")
                                                                                                         .numbersCombination("4789")
                                                                                                         .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                                         .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                                         .markTypes(List.of(MarkType.MELTERS_MARK))
                                                                                                         .sortColumn("registeredOn")
                                                                                                         .sortAsc(false)
                                                                                                         .limit(15)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithFilterAndMultipleMarkAndLicencesAndSort_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "items":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","imageUrl":"https://www.shab.ch/static/marken/pv24897.png"}],
                "totalHits": 1
                }
                """;
        mockSearchMarkRegistrationImagesUseCase();
        final String filter = """
                {
                  "categories": [
                    {"category":"status","items":["INACTIVE"]},
                    {"category":"registeredOn","items":["2025-03-31T22:00:00.000Z","2025-04-08T22:00:00.000Z"]},
                    {"category":"charactersCombination","items":["abCD"]},
                    {"category":"numbersCombination","items":["4789"]},
                    {"category":"descriptorId","items":["d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"]},
                    {"category":"frameId","items":["961adbd4-7180-49f7-91e4-25f832b18bac"]},
                    {"category":"registrationNumber","items":["45765"]},
                    {"category":"ownerId","items":["BP123"]},
                    {"category":"markTypes","items":["MELTERS_MARK"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("filter", filter)
                                         .param("sort", "sort=registeredOn,desc")
                                         .param("limit", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .registeredOnStartDate(LocalDate.of(2025, 4, 1))
                                                                                                         .registeredOnEndDate(LocalDate.of(2025, 4, 9))
                                                                                                         .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                                         .businessId("45765")
                                                                                                         .owner("BP123")
                                                                                                         .charactersCombination("abCD")
                                                                                                         .numbersCombination("4789")
                                                                                                         .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                                         .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                                         .markTypes(List.of(MarkType.MELTERS_MARK))
                                                                                                         .sortColumn("registeredOn")
                                                                                                         .sortAsc(false)
                                                                                                         .limit(15)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithFilterSomeItemsEmptyAndSort_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "items":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","imageUrl":"https://www.shab.ch/static/marken/pv24897.png"}],
                "totalHits": 1
                }
                """;
        mockSearchMarkRegistrationImagesUseCase();
        final String filter = """
                {
                  "categories": [
                    {"category":"status","items":["INACTIVE"]},
                    {"category":"registeredOn","items":["2025-03-31T22:00:00.000Z","2025-04-08T22:00:00.000Z"]},
                    {"category":"charactersCombination","items":["abCD"]},
                    {"category":"numbersCombination","items":["4789"]},
                    {"category":"descriptorId","items":["d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"]},
                    {"category":"frameId","items":["961adbd4-7180-49f7-91e4-25f832b18bac"]},
                    {"category":"registrationNumber","items":["45765"]},
                    {"category":"ownerId","items":[]},
                    {"category":"markTypes","items":[]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("filter", filter)
                                         .param("sort", "sort=registeredOn,desc")
                                         .param("limit", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .registeredOnStartDate(LocalDate.of(2025, 4, 1))
                                                                                                         .registeredOnEndDate(LocalDate.of(2025, 4, 9))
                                                                                                         .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                                         .businessId("45765")
                                                                                                         .owner(null)
                                                                                                         .charactersCombination("abCD")
                                                                                                         .numbersCombination("4789")
                                                                                                         .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                                         .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                                         .markTypes(null)
                                                                                                         .sortColumn("registeredOn")
                                                                                                         .sortAsc(false)
                                                                                                         .limit(15)
                                                                                                         .build());
    }

    @Test
    void givenMultipleDescriptorsAndFramesFilter_whenSearchMarkRegistrationImages_thenUseCaseCalledWithMultipleIds() {
        final String expectedResponseBody = """
                {
                "items":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","imageUrl":"https://www.shab.ch/static/marken/pv24897.png"}],
                "totalHits": 1
                }
                """;
        mockSearchMarkRegistrationImagesUseCase();
        final String filter = """
                {
                  "categories": [
                    {"category":"descriptorId","items":["d028a703-ae4d-413e-b0c6-c92ee2aa4e0c", "e139b814-bf5e-424f-c1d7-d03ff3bb5f1d"]},
                    {"category":"frameId","items":["961adbd4-7180-49f7-91e4-25f832b18bac", "a72bece5-8291-4a08-a2f5-360943c29cbd"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("filter", filter)
                                         .param("limit", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchMarkRegistrationImagesUseCase).search(SearchMarkRegistrationImagesUseCase.Input.builder()
                                                                                                         .markDescriptorIds(List.of(
                                                                                                                 UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"),
                                                                                                                 UUID.fromString("e139b814-bf5e-424f-c1d7-d03ff3bb5f1d")))
                                                                                                         .markFrameIds(List.of(
                                                                                                                 UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"),
                                                                                                                 UUID.fromString("a72bece5-8291-4a08-a2f5-360943c29cbd")))
                                                                                                         .limit(15)
                                                                                                         .build());
    }

    @Test
    void uiApiMarkRegistrationsImagesGet_whenCalledWithUnknownFilter_thenReturn400() {
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/mark-registrations/images")
                                         .param("filter", "invalidFilter$ACTIVE")
                                         .param("pageIndex", "3")
                                         .param("limit", "5"))
                        .andExpect(status().isBadRequest());
        });
    }

    private void mockSearchMarkRegistrationImagesUseCase() {
        final var outputElement = new SearchMarkRegistrationImagesUseCase.Output(1, List.of(
                new SearchMarkRegistrationImagesUseCase.Output.MarkImage(
                        UUID.fromString("1d469f8f-8063-4603-b46d-7a90dc5f673c"),
                        URI.create("https://www.shab.ch/static/marken/pv24897.png")
                ))
        );
        when(searchMarkRegistrationImagesUseCase.search(any())).thenReturn(outputElement);
    }
}