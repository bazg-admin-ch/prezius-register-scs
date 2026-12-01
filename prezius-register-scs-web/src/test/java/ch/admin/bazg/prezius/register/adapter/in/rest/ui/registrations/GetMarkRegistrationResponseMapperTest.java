package ch.admin.bazg.prezius.register.adapter.in.rest.ui.registrations;

import ch.admin.bazg.prezius.register.api.ui.model.ContainedLicenceRegistrationDto;
import ch.admin.bazg.prezius.register.api.ui.model.GetMarkRegistrationResponseDto;
import ch.admin.bazg.prezius.register.api.ui.model.TranslatedDescriptionDto;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Pair;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;

@SpringBootTest(classes = {GetMarkRegistrationResponseMapperImpl.class, GetLicenceRegistrationResponseMapperImpl.class, RegistrationActionMapperImpl.class})
class GetMarkRegistrationResponseMapperTest {

    @Autowired
    private GetMarkRegistrationResponseMapper mapperUnderTest;

    @Test
    void whenMarkDetailIsProvided_thenMapAllDetailFields() throws IllegalAccessException {
        final UUID id = UUID.randomUUID();

        final var businessPartner = OnboardedBusinessPartnerGenerator.generate();
        final var licenceRegistration = Pair.of(RegistrationGenerator.generateAsLicence(), "bpName");
        final MarkRegistration entity = RegistrationGenerator.generateAsMark();
        final var markFrame = MarkFrameGenerator.generate();
        final var markDescriptor = MarkDescriptorGenerator.generate();
        final RegistrationChangeLog registrationChangeLog = RegistrationChangeLogGenerator.generate(rcl -> rcl.oldBusinessPartnerName("oldBusinessPartnerName"));
        final var registrationChangeLogs = List.of(registrationChangeLog, RegistrationChangeLogGenerator.generate());
        FieldUtils.writeField(entity, "id", id, true);
        final GetMarkRegistrationQuery.DeepLinkMapOutput deepLinkMap = new GetMarkRegistrationQuery.DeepLinkMapOutput(
                "dl_de",
                "dl_fr",
                "dl_it",
                "dl_en"
        );

        assertWith(mapperUnderTest.toDto(new GetMarkRegistrationQuery.Output(List.of(), entity, businessPartner, "imageUrl", List.of(markFrame), List.of(markDescriptor), registrationChangeLogs,
                                                                    RegistrationStatus.ACTIVE, licenceRegistration, deepLinkMap,
                                                                    "https://chartera/output/view/dossiergroup?groupId=M-123",
                                                                    "https://epublication/announcements/1", "405-FEDE0001-000001",
                                                                    false, BlockReason.MIN_MARKS_GUARD, id, false,
                                                                    BlockReason.RENEWAL_VIA_LICENCE, licenceRegistration.getFirst().getId())),
                   dto -> {
                       assertThat(dto).isNotNull();
                       assertThat(dto.getId()).isEqualTo(id);
                       assertThat(dto.getBusinessPartnerName()).isEqualTo(businessPartner.getName());
                       assertThat(dto.getBusinessPartnerBusinessType()).isEqualTo(businessPartner.getBusinessType());
                       assertThat(dto.getBusinessPartnerStreet()).isEqualTo(businessPartner.getAddressStreetAndNumber());
                       assertThat(dto.getBusinessPartnerZipCode()).isEqualTo(businessPartner.getAddressZipCode());
                       assertThat(dto.getBusinessPartnerCountry()).isEqualTo(businessPartner.getAddressCountry());
                       assertThat(dto.getBusinessPartnerId()).isEqualTo(businessPartner.getBusinessPartnerId());
                       assertThat(dto.getBusinessPartnerCity()).isEqualTo(businessPartner.getAddressCity());
                       assertThat(dto.getImageUrl()).isEqualTo("imageUrl");
                       assertThat(dto.getStatus()).hasToString(RegistrationStatus.ACTIVE.name());
                       assertThat(dto.getBusinessId()).isEqualTo(entity.getBusinessId());
                       assertThat(dto.getType()).hasToString(entity.getType().name());
                       assertThat(dto.getMarkType()).hasToString(entity.getDetailType().getName());
                       assertThat(dto.getCharactersCombination()).isEqualTo(entity.getCharactersCombination());
                       assertThat(dto.getNumbersCombination()).isEqualTo(entity.getNumbersCombination());
                       assertThat(dto.getRegisteredOn()).isEqualTo(entity.getRegisteredOn());
                       assertThat(dto.getExpiresOn()).isEqualTo(entity.getExpiresOn());
                       assertThat(dto.getShabPublicationDeeplink()).isEqualTo("https://epublication/announcements/1");
                       assertThat(dto.getPublicationNumber()).isEqualTo("405-FEDE0001-000001");
                       assertThat(dto.getDeletable()).isFalse();
                       assertThat(dto.getDeleteBlockReason()).hasToString(BlockReason.MIN_MARKS_GUARD.name());
                       assertThat(dto.getDeleteAlternativeRegistrationId()).isEqualTo(id);
                       assertThat(dto.getRenewable()).isFalse();
                       assertThat(dto.getRenewBlockReason()).hasToString(BlockReason.RENEWAL_VIA_LICENCE.name());
                       assertThat(dto.getRenewAlternativeRegistrationId()).isEqualTo(licenceRegistration.getFirst().getId());
                       assertThat(dto.getMarkFrames().getFirst()).isNotNull();
                       assertWith(dto.getMarkFrames().getFirst(), markFrameDto -> {
                           assertThat(markFrameDto.getTranslatedDescription()).isNotNull();
                           assertTranslatedDescription(markFrameDto.getTranslatedDescription(), markFrame.getTranslatedDescription());
                       });
                       assertThat(dto.getMarkDescriptors().getFirst()).isNotNull();
                       assertWith(dto.getMarkDescriptors().getFirst(), markDescriptorDto -> {
                           assertThat(markDescriptorDto.getTranslatedDescription()).isNotNull();
                           assertTranslatedDescription(markDescriptorDto.getTranslatedDescription(), markDescriptor.getTranslatedDescription());
                       });
                       assertThat(dto.getChangeLogs()).isNotEmpty();
                       assertWith(dto.getChangeLogs().getFirst(), changeLogsDto -> {
                           assertThat(changeLogsDto.getChangeType()).hasToString(registrationChangeLogs.getFirst().getChangeType().name());
                           assertThat(changeLogsDto.getOldBusinessPartnerName()).isEqualTo(registrationChangeLogs.getFirst().getOldBusinessPartnerName());
                           assertThat(changeLogsDto.getChangedOn()).isEqualTo(registrationChangeLogs.getFirst().getChangedOn());
                       });
                       assertLicenceRegistration(dto.getLicenceRegistration(), licenceRegistration);
                       assertThat(dto.getPdfDeepLink()).isNotNull();
                       assertWith(dto.getPdfDeepLink(), pdfDeepLinkDto -> {
                           assertThat(pdfDeepLinkDto.getDeepLinkDe()).isEqualTo(deepLinkMap.deepLinkDe());
                           assertThat(pdfDeepLinkDto.getDeepLinkFr()).isEqualTo(deepLinkMap.deepLinkFr());
                           assertThat(pdfDeepLinkDto.getDeepLinkIt()).isEqualTo(deepLinkMap.deepLinkIt());
                           assertThat(pdfDeepLinkDto.getDeepLinkEn()).isEqualTo(deepLinkMap.deepLinkEn());
                       });
                   });
    }

    @Test
    void whenMarkHasNoLicence_thenMapDetailWithoutLicence() throws IllegalAccessException {
        final UUID id = UUID.randomUUID();

        final var businessPartner = OnboardedBusinessPartnerGenerator.generate();
        final MarkRegistration entity = RegistrationGenerator.generateAsMark();
        final var markFrame = MarkFrameGenerator.generate();
        final var markDescriptor = MarkDescriptorGenerator.generate();
        final RegistrationChangeLog registrationChangeLog = RegistrationChangeLogGenerator.generate(rcl -> rcl.oldBusinessPartnerName("oldBusinessPartnerName"));
        final var registrationChangeLogs = List.of(registrationChangeLog, RegistrationChangeLogGenerator.generate());
        FieldUtils.writeField(entity, "id", id, true);
        final GetMarkRegistrationQuery.DeepLinkMapOutput deepLinkMap = new GetMarkRegistrationQuery.DeepLinkMapOutput(
                "dl_de",
                "dl_fr",
                "dl_it",
                "dl_en"
        );

        final GetMarkRegistrationResponseDto dto = mapperUnderTest.toDto(
                new GetMarkRegistrationQuery.Output(List.of(), entity, businessPartner, "imageUrl", List.of(markFrame), List.of(markDescriptor), registrationChangeLogs,
                                                    RegistrationStatus.ACTIVE, null, deepLinkMap,
                                                    "https://chartera/output/view/dossiergroup?groupId=M-456",
                                                    null, null,
                                                    true, null, null, true, null, null));

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(id);
        assertThat(dto.getBusinessPartnerName()).isEqualTo(businessPartner.getName());
        assertThat(dto.getBusinessPartnerBusinessType()).isEqualTo(businessPartner.getBusinessType());
        assertThat(dto.getBusinessPartnerStreet()).isEqualTo(businessPartner.getAddressStreetAndNumber());
        assertThat(dto.getBusinessPartnerZipCode()).isEqualTo(businessPartner.getAddressZipCode());
        assertThat(dto.getBusinessPartnerId()).isEqualTo(businessPartner.getBusinessPartnerId());
        assertThat(dto.getBusinessPartnerCountry()).isEqualTo(businessPartner.getAddressCountry());
        assertThat(dto.getBusinessPartnerCity()).isEqualTo(businessPartner.getAddressCity());
        assertThat(dto.getImageUrl()).isEqualTo("imageUrl");
        assertThat(dto.getStatus()).hasToString(RegistrationStatus.ACTIVE.name());
        assertThat(dto.getBusinessId()).isEqualTo(entity.getBusinessId());
        assertThat(dto.getType()).hasToString(entity.getType().name());
        assertThat(dto.getMarkType()).hasToString(entity.getDetailType().getName());
        assertThat(dto.getCharactersCombination()).isEqualTo(entity.getCharactersCombination());
        assertThat(dto.getNumbersCombination()).isEqualTo(entity.getNumbersCombination());
        assertThat(dto.getRegisteredOn()).isEqualTo(entity.getRegisteredOn());
        assertThat(dto.getExpiresOn()).isEqualTo(entity.getExpiresOn());
        assertThat(dto.getDeletable()).isTrue();
        assertThat(dto.getDeleteBlockReason()).isNull();
        assertThat(dto.getDeleteAlternativeRegistrationId()).isNull();
        assertThat(dto.getRenewable()).isTrue();
        assertThat(dto.getRenewBlockReason()).isNull();
        assertThat(dto.getRenewAlternativeRegistrationId()).isNull();

        assertThat(dto.getMarkFrames().getFirst()).isNotNull();
        assertThat(dto.getMarkFrames().getFirst().getTranslatedDescription()).isNotNull();
        assertTranslatedDescription(dto.getMarkFrames().getFirst().getTranslatedDescription(), markFrame.getTranslatedDescription());
        assertThat(dto.getMarkDescriptors().getFirst()).isNotNull();
        assertThat(dto.getMarkDescriptors().getFirst().getTranslatedDescription()).isNotNull();
        assertTranslatedDescription(dto.getMarkDescriptors().getFirst().getTranslatedDescription(), markDescriptor.getTranslatedDescription());

        assertThat(dto.getChangeLogs()).isNotEmpty();
        assertThat(dto.getChangeLogs().getFirst().getChangeType()).hasToString(registrationChangeLogs.getFirst().getChangeType().name());
        assertThat(dto.getChangeLogs().getFirst().getOldBusinessPartnerName()).isEqualTo(registrationChangeLogs.getFirst().getOldBusinessPartnerName());
        assertThat(dto.getChangeLogs().getFirst().getChangedOn()).isEqualTo(registrationChangeLogs.getFirst().getChangedOn());

        assertThat(dto.getLicenceRegistration()).isNull();
    }

    private void assertTranslatedDescription(final TranslatedDescriptionDto actual,
                                             final ch.admin.bazg.prezius.register.domain.persisted.markattributes.TranslatedDescription expected) {
        assertThat(expected.getDescriptionDe()).isEqualTo(actual.getDescriptionDe());
        assertThat(expected.getDescriptionFr()).isEqualTo(actual.getDescriptionFr());
        assertThat(expected.getDescriptionIt()).isEqualTo(actual.getDescriptionIt());
        assertThat(expected.getDescriptionEn()).isEqualTo(actual.getDescriptionEn());
    }

    private void assertLicenceRegistration(final ContainedLicenceRegistrationDto actual, final Pair<LicenceRegistration, String> expected) {
        assertThat(actual).isNotNull();
        final var licenceRegistration = expected.getFirst();
        assertThat(actual.getId()).isEqualTo(licenceRegistration.getId());
        assertThat(actual.getBusinessId()).isEqualTo(licenceRegistration.getBusinessId());
        assertThat(actual.getLicenceType()).hasToString(licenceRegistration.getLicenceType().name());
        assertThat(actual.getBusinessPartnerName()).isEqualTo(expected.getSecond());
    }
}
