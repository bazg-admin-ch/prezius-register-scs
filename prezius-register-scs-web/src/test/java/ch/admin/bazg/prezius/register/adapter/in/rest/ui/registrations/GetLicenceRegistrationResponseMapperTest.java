package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.ContainedMarkRegistrationDto;
import ch.admin.bazg.prezius.register.api.ui.model.GetLicenceRegistrationResponseDto;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetLicenceRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;

@SpringBootTest(classes = {GetMarkRegistrationResponseMapperImpl.class, GetLicenceRegistrationResponseMapperImpl.class, RegistrationActionMapperImpl.class})
class GetLicenceRegistrationResponseMapperTest {

    @Autowired
    private GetLicenceRegistrationResponseMapper mapperUnderTest;

    @Test
    void whenLicenceDetailIsProvided_thenMapAllDetailFields() throws IllegalAccessException {
        final var id = UUID.randomUUID();

        final var businessPartner = OnboardedBusinessPartnerGenerator.generate();
        final var markRegistrationOutput = GetLicenceRegistrationQuery.ContainerMarkRegistrationOutput.builder()
                                                                                                      .markRegistration(RegistrationGenerator.generateAsMark())
                                                                                                      .businessPartnerName("bpName")
                                                                                                      .imageUrl(URI.create("https://metallo.prezioso/image/1465234"))
                                                                                                      .build();

        final var entity = RegistrationGenerator.generateAsLicence();
        final var registrationChangeLog = RegistrationChangeLogGenerator.generate(rcl -> rcl.oldBusinessPartnerName("oldBusinessPartnerName"));
        final var registrationChangeLogs = List.of(registrationChangeLog, RegistrationChangeLogGenerator.generate());
        FieldUtils.writeField(entity, "id", id, true);

        final var deepLinkMap = new GetLicenceRegistrationQuery.DeepLinkMapOutput(
                "dl_de",
                "dl_fr",
                "dl_it",
                "dl_en");

        final var output = new GetLicenceRegistrationQuery.Output(
                java.util.List.of(),
                entity,
                businessPartner,
                registrationChangeLogs,
                RegistrationStatus.ACTIVE,
                List.of(markRegistrationOutput),
                deepLinkMap,
                "https://chartera/output/view/dossiergroup?groupId=B-789",
                "https://epublication/announcements/1",
                "405-FEDE0001-000001",
                false,
                BlockReason.MIN_MARKS_GUARD,
                id,
                false,
                BlockReason.TYPE_NOT_ALLOWED,
                null
        );

        final GetLicenceRegistrationResponseDto dto = mapperUnderTest.toDto(output);

        assertWith(dto, getLicenceRegistrationResponseDto -> {
            assertThat(getLicenceRegistrationResponseDto).isNotNull();
            assertThat(getLicenceRegistrationResponseDto.getId()).isEqualTo(id);
            assertThat(getLicenceRegistrationResponseDto.getStatus()).hasToString(RegistrationStatus.ACTIVE.name());
            assertThat(getLicenceRegistrationResponseDto.getBusinessId()).isEqualTo(entity.getBusinessId());
            assertThat(getLicenceRegistrationResponseDto.getType()).hasToString(entity.getType().name());
            assertThat(getLicenceRegistrationResponseDto.getShabPublicationDeeplink()).isEqualTo("https://epublication/announcements/1");
            assertThat(getLicenceRegistrationResponseDto.getPublicationNumber()).isEqualTo("405-FEDE0001-000001");
            assertThat(getLicenceRegistrationResponseDto.getLicenceType()).hasToString(entity.getDetailType().getName());
            assertThat(getLicenceRegistrationResponseDto.getRegisteredOn()).isEqualTo(entity.getRegisteredOn());
            assertThat(getLicenceRegistrationResponseDto.getExpiresOn()).isEqualTo(entity.getExpiresOn());
            assertThat(getLicenceRegistrationResponseDto.getDeletable()).isFalse();
            assertThat(getLicenceRegistrationResponseDto.getDeleteBlockReason()).hasToString(BlockReason.MIN_MARKS_GUARD.name());
            assertThat(getLicenceRegistrationResponseDto.getDeleteAlternativeRegistrationId()).isEqualTo(id);
            assertThat(getLicenceRegistrationResponseDto.getRenewable()).isFalse();
            assertThat(getLicenceRegistrationResponseDto.getRenewBlockReason()).hasToString(BlockReason.TYPE_NOT_ALLOWED.name());
            assertThat(getLicenceRegistrationResponseDto.getRenewAlternativeRegistrationId()).isNull();

            assertThat(getLicenceRegistrationResponseDto.getBusinessPartnerName()).isEqualTo(businessPartner.getName());
            assertThat(getLicenceRegistrationResponseDto.getBusinessPartnerBusinessType()).isEqualTo(businessPartner.getBusinessType());
            assertThat(getLicenceRegistrationResponseDto.getBusinessPartnerStreet()).isEqualTo(businessPartner.getAddressStreetAndNumber());
            assertThat(getLicenceRegistrationResponseDto.getBusinessPartnerZipCode()).isEqualTo(businessPartner.getAddressZipCode());
            assertThat(getLicenceRegistrationResponseDto.getBusinessPartnerCity()).isEqualTo(businessPartner.getAddressCity());
            assertThat(getLicenceRegistrationResponseDto.getBusinessPartnerCountry()).isEqualTo(businessPartner.getAddressCountry());
        });

        assertWith(dto.getPdfDeepLink(), pdfDeepLinkDto -> {
            assertThat(pdfDeepLinkDto).isNotNull();
            assertThat(pdfDeepLinkDto.getDeepLinkDe()).isEqualTo(deepLinkMap.deepLinkDe());
            assertThat(pdfDeepLinkDto.getDeepLinkFr()).isEqualTo(deepLinkMap.deepLinkFr());
            assertThat(pdfDeepLinkDto.getDeepLinkIt()).isEqualTo(deepLinkMap.deepLinkIt());
            assertThat(pdfDeepLinkDto.getDeepLinkEn()).isEqualTo(deepLinkMap.deepLinkEn());
        });

        final var firstChangeLog = registrationChangeLogs.getFirst();
        assertThat(dto.getChangeLogs()).isNotEmpty();
        assertWith(dto.getChangeLogs().getFirst(), changeLogDto -> {
            assertThat(changeLogDto.getChangeType()).hasToString(firstChangeLog.getChangeType().name());
            assertThat(changeLogDto.getOldBusinessPartnerName()).isEqualTo(firstChangeLog.getOldBusinessPartnerName());
            assertThat(changeLogDto.getChangedOn()).isEqualTo(firstChangeLog.getChangedOn());
        });

        assertWith(dto.getMarkRegistrations().getFirst(), containedMarkRegistrationDto ->
                assertMarkRegistration(containedMarkRegistrationDto, markRegistrationOutput));
    }

    private void assertMarkRegistration(final ContainedMarkRegistrationDto actual,
                                        final GetLicenceRegistrationQuery.ContainerMarkRegistrationOutput expected) {
        assertWith(actual, it -> {
            assertThat(it).isNotNull();
            assertThat(it.getId()).isEqualTo(expected.markRegistration().getId());
            assertThat(it.getBusinessId()).isEqualTo(expected.markRegistration().getBusinessId());
            assertThat(it.getMarkType()).hasToString(expected.markRegistration().getMarkType().name());
            assertThat(it.getBusinessPartnerName()).isEqualTo(expected.businessPartnerName());
            assertThat(it.getImageUrl()).isEqualTo(expected.imageUrl());
            assertThat(it.getRegisteredOn()).isEqualTo(expected.markRegistration().getRegisteredOn());
        });
    }
}
