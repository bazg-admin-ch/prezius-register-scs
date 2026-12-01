package ch.admin.bazg.prezius.register.adapter.out.rest.application;

import ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationStatus;
import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationApplicationDto;
import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.fail;

@ActiveProfiles("test")
@SpringBootTest(classes = {RegistrationApplicationDtoMapperImpl.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class RegistrationApplicationDtoMapperTest {

    private static final List<String> markTypes = Arrays.stream(MarkType.values()).map(Enum::name).toList();
    private static final List<String> licenceTypes = Arrays.stream(LicenceType.values()).map(Enum::name).toList();
    private static final List<String> agreementTypes = Arrays.stream(AgreementType.values()).map(Enum::name).toList();

    private final RegistrationApplicationDtoMapper mapperUnderTest;

    @Test
    void givenApprovalAttributes_whenMapping_thenPreservesAttributesAndSourceRegistration() {
        final var applicationId = UUID.randomUUID();
        final var sourceId = UUID.randomUUID();
        final var frameIds = List.of(UUID.randomUUID());
        final var descriptorIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        final var dto = RegistrationApplicationDto.builder()
                .registrationDetailType(RegistrationDetailType.INDIVIDUAL_MELTERS_LICENCE)
                .charactersCombination("AB").numbersCombination("0012")
                .markFrameIds(frameIds).markDescriptorIds(descriptorIds)
                .markImageSourceRegistrationId(sourceId).build();

        final var result = mapperUnderTest.toModel(dto, applicationId);

        assertThat(result.id()).isEqualTo(applicationId);
        assertThat(result.markImageSourceRegistrationId()).isEqualTo(sourceId);
        assertThat(result.charactersCombination()).isEqualTo("AB");
        assertThat(result.numbersCombination()).isEqualTo("0012");
        assertThat(result.markFrameIds()).isEqualTo(frameIds);
        assertThat(result.markDescriptorIds()).isEqualTo(descriptorIds);
    }

    @Test
    void givenNoApprovalAttributes_whenMapping_thenPreservesEmptyValues() {
        final var dto = RegistrationApplicationDto.builder()
                .registrationDetailType(RegistrationDetailType.RESPONSIBILITY_MARK)
                .markFrameIds(List.of()).markDescriptorIds(List.of()).build();

        final var result = mapperUnderTest.toModel(dto, UUID.randomUUID());

        assertThat(result.charactersCombination()).isNull();
        assertThat(result.numbersCombination()).isNull();
        assertThat(result.markFrameIds()).isEqualTo(List.of());
        assertThat(result.markDescriptorIds()).isEqualTo(List.of());
    }

    @ParameterizedTest
    @EnumSource(RegistrationDetailType.class)
    void toModel_ReturnCorrectlyMappedObject(final RegistrationDetailType registrationDetailType) {
        final UUID applicationId = UUID.randomUUID();
        final UUID requiredRegistrationId = UUID.randomUUID();
        final String businessPartnerId = "1000012345";
        final LocalDate date = LocalDate.of(2025, 12, 17);
        final RegistrationApplicationDto applicationDto = RegistrationApplicationDto.builder()
                .businessPartnerId(businessPartnerId)
                .registrationDetailType(registrationDetailType)
                .status(ApplicationStatus.APPROVED)
                .requiredRegistrationId(requiredRegistrationId)
                .submittedAt(date)
                .build();

        final var model = mapperUnderTest.toModel(applicationDto, applicationId);

        assertThat(model.id()).isEqualTo(applicationId);
        assertThat(model.businessPartnerId()).isEqualTo(businessPartnerId);
        assertThat(model.submittedAt()).isEqualTo(date);
        assertThat(model.requiredRegistrationId()).isEqualTo(requiredRegistrationId);
        if(markTypes.contains(model.registrationDetailType().toString())) {
            assertThat(model.registrationDetailType()).isEqualTo(MarkType.valueOf(registrationDetailType.name()));
        } else if(licenceTypes.contains(model.registrationDetailType().toString())) {
            assertThat(model.registrationDetailType()).isEqualTo(LicenceType.valueOf(registrationDetailType.name()));
        } else if(agreementTypes.contains(model.registrationDetailType().toString())) {
            assertThat(model.registrationDetailType()).isEqualTo(AgreementType.valueOf(registrationDetailType.name()));
        } else {
            fail("Unknown RegistrationDetailType: " + registrationDetailType);
        }
    }
}
