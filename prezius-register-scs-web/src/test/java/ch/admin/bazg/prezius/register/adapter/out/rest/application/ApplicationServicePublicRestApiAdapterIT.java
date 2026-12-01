package ch.admin.bazg.prezius.register.adapter.out.rest.application;

import ch.admin.bazg.prezius.application.publicapi.client.api.GetApplicationApi;
import ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationStatus;
import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationApplicationDto;
import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.common.mocks.ITMockConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.UUID;

import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_KAFKA;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.MOCK_MESSAGESENDER;
import static ch.admin.bazg.prezius.register.common.mocks.MockProfiles.TEST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ActiveProfiles({TEST, MOCK_MESSAGESENDER, MOCK_KAFKA, MOCK_JEAPRESTCLIENT})
@SpringBootTest(classes = ITMockConfiguration.class, properties = {"kafka.enabled=false"})
class ApplicationServicePublicRestApiAdapterIT {

    @Autowired
    private ApplicationServicePublicRestApiAdapter adapterUnderTest;

    @MockitoBean
    GetApplicationApi getApplicationApi;

    @Test
    void getById_whenEndpointReturnsApplicationDto_thenReturnMappedApplication() {
        final UUID applicationId = UUID.randomUUID();
        final String businessPartnerId = "1000012345";
        final LocalDate date = LocalDate.of(2025, 12, 17);
        final RegistrationApplicationDto applicationDto = RegistrationApplicationDto.builder()
                .businessPartnerId(businessPartnerId)
                .registrationDetailType(RegistrationDetailType.PURCHASE_REGISTRATION)
                .status(ApplicationStatus.APPROVED)
                .submittedAt(date)
                .build();
        when(getApplicationApi.getApplication(any())).thenReturn(applicationDto);
        ReflectionTestUtils.setField(adapterUnderTest, "getApplicationApi", getApplicationApi);

        final var application = this.adapterUnderTest.getById(applicationId);

        assertThat(application.businessPartnerId()).isEqualTo(businessPartnerId);
        assertThat(application.registrationDetailType()).isEqualTo(LicenceType.PURCHASE_REGISTRATION);
        assertThat(application.submittedAt()).isEqualTo(date);
        assertThat(application.id()).isEqualTo(applicationId);
    }
}
