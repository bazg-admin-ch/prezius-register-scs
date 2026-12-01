package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchRegistrationsUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationToken;
import ch.admin.bit.jeap.security.test.resource.JeapAuthenticationTestTokenBuilder;
import lombok.SneakyThrows;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class RegistrationUiRestControllerSearchIT extends ITBase {

    private static final String BUSINESS_PARTNER = "10000012345";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchRegistrationsUseCase searchRegistrationsUseCase;

    @Test
    void whenCalledWithoutFilterAndSort_thenUseCaseIsCalledWithRightParameters() {
        mockUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("pageIndex", "3")
                                                             .param("pageSize", "5"))
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .pageIndex(3)
                                                                                       .pageSize(5)
                                                                                       .build());
    }

    @Test
    void whenCalledWithoutFilterAndWithWrongSort_thenUseCaseIsCalledWithRightParameters() {
        mockUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("pageIndex", "3")
                                                             .param("pageSize", "5")
                                                             .param("sort", "sorting=id")
                                )
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .pageIndex(3)
                                                                                       .pageSize(5)
                                                                                       .sortColumn(null)
                                                                                       .build());
    }

    @Test
    void whenCalledWithoutFilterAndWithEmptySort_thenUseCaseIsCalledWithRightParameters() {
        mockUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("pageIndex", "3")
                                                             .param("pageSize", "5")
                                                             .param("sort", "sort=")
                                )
                        .andExpect(status().isOk())
                        .andReturn().getResponse();
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .pageIndex(3)
                                                                                       .pageSize(5)
                                                                                       .sortColumn(null)
                                                                                       .build());
    }

    @Test
    void whenCalledWithFilterAndSortAndOnlyOneDate_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "content":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","businessId":"PMML-000001","businessPartnerName":"Rolex","businessPartnerBusinessType":"","type":"LICENCE","subType":"MELTERS_LICENCE","registeredOn":"2025-07-03","status":"ACTIVE"}],
                "pageNumber": 0,
                "pageSize": 15,
                "totalElements": 1,
                "totalPages": 1
                }
                """;
        mockUseCase();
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
                    {"category":"markAndLicenceTypes","items":["MELTERS_LICENCE"]},
                    {"category":"businessPartnerId","items":["BP_TEST_001"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("filter", filter)
                                                             .param("sort", "sort=registeredOn,desc")
                                                             .param("pageIndex", "2")
                                                             .param("pageSize", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .registeredOnStartDate(null)
                                                                                       .registeredOnEndDate(null)
                                                                                       .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                       .businessId("45765")
                                                                                       .owner("BP123")
                                                                                       .charactersCombination("abCD")
                                                                                       .numbersCombination("4789")
                                                                                       .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                       .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                       .markAndLicenceTypes(List.of(LicenceType.MELTERS_LICENCE))
                                                                                       .businessPartnerId("BP_TEST_001")
                                                                                       .sortColumn("registeredOn")
                                                                                       .sortAsc(false)
                                                                                       .pageIndex(2)
                                                                                       .pageSize(15)
                                                                                       .build());
    }

    @Test
    void whenCalledWithFilterAndSort_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "content":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","businessId":"PMML-000001","businessPartnerName":"Rolex","businessPartnerBusinessType":"","type":"LICENCE","subType":"MELTERS_LICENCE","registeredOn":"2025-07-03","status":"ACTIVE"}],
                "pageNumber": 0,
                "pageSize": 15,
                "totalElements": 1,
                "totalPages": 1
                }
                """;
        mockUseCase();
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
                    {"category":"markAndLicenceTypes","items":["MELTERS_LICENCE"]},
                    {"category":"businessPartnerId","items":["BP_TEST_001"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("filter", filter)
                                                             .param("sort", "sort=registeredOn,desc")
                                                             .param("pageIndex", "2")
                                                             .param("pageSize", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .registeredOnStartDate(LocalDate.of(2025, 4, 1))
                                                                                       .registeredOnEndDate(LocalDate.of(2025, 4, 9))
                                                                                       .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                       .businessId("45765")
                                                                                       .owner("BP123")
                                                                                       .charactersCombination("abCD")
                                                                                       .numbersCombination("4789")
                                                                                       .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                       .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                       .markAndLicenceTypes(List.of(LicenceType.MELTERS_LICENCE))
                                                                                       .businessPartnerId("BP_TEST_001")
                                                                                       .sortColumn("registeredOn")
                                                                                       .sortAsc(false)
                                                                                       .pageIndex(2)
                                                                                       .pageSize(15)
                                                                                       .build());
    }

    @Test
    void whenCalledWithFilterAndMultipleMarkAndLicencesAndSort_thenUseCaseIsCalledWithRightParameters() {
        final String expectedResponseBody = """
                {
                "content":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","businessId":"PMML-000001","businessPartnerName":"Rolex","businessPartnerBusinessType":"","type":"LICENCE","subType":"MELTERS_LICENCE","registeredOn":"2025-07-03","status":"ACTIVE"}],
                "pageNumber": 0,
                "pageSize": 15,
                "totalElements": 1,
                "totalPages": 1
                }
                """;
        mockUseCase();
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
                    {"category":"markAndLicenceTypes","items":["MELTERS_MARK", "MELTERS_LICENCE"]},
                    {"category":"businessPartnerId","items":["BP_TEST_001"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("filter", filter)
                                                             .param("sort", "sort=registeredOn,desc")
                                                             .param("pageIndex", "2")
                                                             .param("pageSize", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .registeredOnStartDate(LocalDate.of(2025, 4, 1))
                                                                                       .registeredOnEndDate(LocalDate.of(2025, 4, 9))
                                                                                       .registrationStatus(RegistrationStatus.INACTIVE)
                                                                                       .businessId("45765")
                                                                                       .owner("BP123")
                                                                                       .charactersCombination("abCD")
                                                                                       .numbersCombination("4789")
                                                                                       .markDescriptorId(UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"))
                                                                                       .markFrameId(UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"))
                                                                                       .markAndLicenceTypes(List.of(MarkType.MELTERS_MARK, LicenceType.MELTERS_LICENCE))
                                                                                       .businessPartnerId("BP_TEST_001")
                                                                                       .sortColumn("registeredOn")
                                                                                       .sortAsc(false)
                                                                                       .pageIndex(2)
                                                                                       .pageSize(15)
                                                                                       .build());
    }

    @Test
    void givenMultipleDescriptorsAndFramesFilter_whenSearchRegistrations_thenUseCaseCalledWithMultipleIds() {
        final String expectedResponseBody = """
                {
                "content":[{"id":"1d469f8f-8063-4603-b46d-7a90dc5f673c","businessId":"PMML-000001","businessPartnerName":"Rolex","businessPartnerBusinessType":"","type":"LICENCE","subType":"MELTERS_LICENCE","registeredOn":"2025-07-03","status":"ACTIVE"}],
                "pageNumber": 0,
                "pageSize": 15,
                "totalElements": 1,
                "totalPages": 1
                }
                """;
        mockUseCase();
        final String filter = """
                {
                  "categories": [
                    {"category":"descriptorId","items":["d028a703-ae4d-413e-b0c6-c92ee2aa4e0c", "e139b814-bf5e-424f-c1d7-d03ff3bb5f1d"]},
                    {"category":"frameId","items":["961adbd4-7180-49f7-91e4-25f832b18bac", "a72bece5-8291-4a08-a2f5-360943c29cbd"]}
                  ]
                }
                """;
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("filter", filter)
                                                             .param("pageIndex", "0")
                                                             .param("pageSize", "15"))
                        .andExpect(status().isOk())
                        .andExpect(content().json(expectedResponseBody));
        });

        verify(this.searchRegistrationsUseCase).search(SearchRegistrationsUseCase.Input.builder()
                                                                                       .markDescriptorIds(List.of(
                                                                                               UUID.fromString("d028a703-ae4d-413e-b0c6-c92ee2aa4e0c"),
                                                                                               UUID.fromString("e139b814-bf5e-424f-c1d7-d03ff3bb5f1d")))
                                                                                       .markFrameIds(List.of(
                                                                                               UUID.fromString("961adbd4-7180-49f7-91e4-25f832b18bac"),
                                                                                               UUID.fromString("a72bece5-8291-4a08-a2f5-360943c29cbd")))
                                                                                       .pageIndex(0)
                                                                                       .pageSize(15)
                                                                                       .build());
    }

    @Test
    void whenCalledWithUnknownFilter_thenReturn400() {
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(validAuthentication()))
                                                             .param("filter", "invalidFilter$ACTIVE")
                                                             .param("pageIndex", "3")
                                                             .param("pageSize", "5"))
                        .andExpect(status().isBadRequest());
        });
    }

    @Test
    void whenCalledWithInvalidRole_thenReturn200BecauseEndpointIsPublic() {
        mockUseCase();
        assertDoesNotThrow(() -> {
            this.mockMvc.perform(get("/ui-api/registrations").with(authentication(invalidRole()))
                                                             .param("pageIndex", "3")
                                                             .param("pageSize", "5"))
                        .andExpect(status().isOk());
        });
    }

    @SneakyThrows
    private void mockUseCase() {
        final var outputElement = new SearchRegistrationsUseCase.Output(
                RegistrationGenerator.generateAsLicence(r -> r
                                                                .shabSequenceNumber(1L)
                                                                .licenceType(LicenceType.MELTERS_LICENCE)
                                                                .registeredOn(LocalDate.of(2025, 7, 3))
                                                       ),
                OnboardedBusinessPartnerGenerator.generate(b -> b.name("Rolex")),
                RegistrationStatus.ACTIVE
        );
        FieldUtils.writeField(outputElement.registration(), "id", UUID.fromString("1d469f8f-8063-4603-b46d-7a90dc5f673c"), true);
        when(this.searchRegistrationsUseCase.search(any())).thenReturn(new PageImpl<>(List.of(outputElement), PageRequest.of(0, 15), 1));
    }

    private JeapAuthenticationToken validAuthentication() {
        final var role = SemanticApplicationRole.builder().system("prezius").resource("registration").operation("read").build();
        return JeapAuthenticationTestTokenBuilder.create().withBusinessPartnerRoles(BUSINESS_PARTNER, role).build();
    }

    private JeapAuthenticationToken invalidRole() {
        final var role = SemanticApplicationRole.builder().system("prezius").resource("other").operation("write").build();
        return JeapAuthenticationTestTokenBuilder.create().withBusinessPartnerRoles(BUSINESS_PARTNER, role).build();
    }
}