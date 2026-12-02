package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetMarkRegistrationHandlerIT extends ITBase {

    private final GetMarkRegistrationHandler handlerUnderTest;

    @Test
    void whenMarkRegistrationExists_thenReturnIt() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b
                .companyName(null).legalForm(null).personFirstName("Jean Pierre").personLastName("Du Pont")));
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(b -> b
                .name("Rolex")
                .addressStreet1("street")
                .addressStreet2("number")
                .addressStreet3("1")
                .addressZipCode("3014")
                .addressCity("Bern")));
        final var licenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(mr -> mr
                .businessPartner(businessPartner)));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .shabSequenceNumber(37895)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().plusYears(2))
                        .licenceRegistration(licenceRegistration)));
        final var changeLog = storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingMarkRegistration)));
        final var registrationId = existingMarkRegistration.getId();
        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.markRegistration().getId()).isEqualTo(registrationId);
        assertThat(result.businessPartner()).isNotNull();
        assertThat(result.businessPartner().getName()).isEqualTo(existingLegacyOwner.getName());
        assertThat(result.businessPartner().getBusinessType()).isEqualTo(existingLegacyOwner.getBusinessType());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingLegacyOwner.getAddressCity());
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo(existingLegacyOwner.getAddressStreetAndNumber());
        assertThat(result.businessPartner().getAddressCountry()).isEqualTo(existingLegacyOwner.getAddressCountry());
        assertThat(result.imageUrl()).contains(String.valueOf(existingMarkRegistration.getShabSequenceNumber()));
        assertThat(result.registrationStatus()).isEqualTo(existingMarkRegistration.getStatus());
        assertThat(result.changeLogs()).isNotEmpty();
        assertThat(result.changeLogs().getFirst().getId()).usingRecursiveComparison().isEqualTo(changeLog.getId());
        assertThat(result.licenceRegistrationPair().getFirst().getId()).isEqualTo(licenceRegistration.getId());
        assertThat(result.licenceRegistrationPair().getSecond()).isEqualTo("Jean Pierre Du Pont");
    }

    @Test
    void whenMarkRegistrationExistsWithNoLicenceRegistration_thenReturnIt() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(b -> b
                .name("Rolex")
                .addressStreet1("street")
                .addressStreet2("number")
                .addressStreet3("1")
                .addressZipCode("3014")
                .addressCity("Bern")));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .shabSequenceNumber(37895)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().plusYears(2))
                        .licenceRegistration(null)));
        final var changeLog = storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingMarkRegistration)));
        final var registrationId = existingMarkRegistration.getId();
        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.markRegistration().getId()).isEqualTo(registrationId);
        assertThat(result.businessPartner()).isNotNull();
        assertThat(result.businessPartner().getName()).isEqualTo(existingLegacyOwner.getName());
        assertThat(result.businessPartner().getBusinessType()).isEqualTo(existingLegacyOwner.getBusinessType());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingLegacyOwner.getAddressCity());
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo(existingLegacyOwner.getAddressStreetAndNumber());
        assertThat(result.businessPartner().getAddressCountry()).isEqualTo(existingLegacyOwner.getAddressCountry());
        assertThat(result.imageUrl()).contains(String.valueOf(existingMarkRegistration.getShabSequenceNumber()));
        assertThat(result.registrationStatus()).isEqualTo(existingMarkRegistration.getStatus());
        assertThat(result.changeLogs()).isNotEmpty();
        assertThat(result.changeLogs().getFirst().getId()).usingRecursiveComparison().isEqualTo(changeLog.getId());
        assertThat(result.licenceRegistrationPair()).isNull();
    }

    @Test
    void whenNoDocumentIdProvided_thenReturnEmptyURLs() {
        storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(markRegistrationBuilder ->
                                                                                                              markRegistrationBuilder.pdfDocumentId(null)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingMarkRegistration)));
        final var registrationId = existingMarkRegistration.getId();
        final var result = handlerUnderTest.get(registrationId);

        assertWith(result.deepLinkMap(), deepLinkMapOutput -> {
            assertThat(deepLinkMapOutput).isNotNull();
            assertThat(deepLinkMapOutput.deepLinkDe()).isEqualTo("");
            assertThat(deepLinkMapOutput.deepLinkFr()).isEqualTo("");
            assertThat(deepLinkMapOutput.deepLinkIt()).isEqualTo("");
            assertThat(deepLinkMapOutput.deepLinkEn()).isEqualTo("");
        });
    }

    @Test
    void whenPublicationDataSet_thenReturnDeeplinkAndPublicationNumber() {
        storageHelper.store(LegacyOwnerGenerator.generate());
        final UUID publicationId = UUID.randomUUID();
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .publicationId(publicationId)
                .publicationNumber("405-FEDE0001-000001")));

        final var result = handlerUnderTest.get(existingMarkRegistration.getId());

        assertThat(result.shabPublicationDeeplink()).isEqualTo("https://preview.epublication.ch/announcements/" + publicationId);
        assertThat(result.publicationNumber()).isEqualTo("405-FEDE0001-000001");
    }

    @Test
    void whenNoPublicationData_thenReturnNoDeeplinkAndNoPublicationNumber() {
        storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .publicationId(null)
                .publicationNumber(null)));

        final var result = handlerUnderTest.get(existingMarkRegistration.getId());

        assertThat(result.shabPublicationDeeplink()).isNull();
        assertThat(result.publicationNumber()).isNull();
    }

    @Test
    void whenRegistrationDoesNotExist_thenThrowException() {
        final var id = UUID.randomUUID();

        assertThrows(RegistrationNotFoundException.class, () -> handlerUnderTest.get(id));
    }

    @Test
    void whenActiveStandaloneMarkExists_thenRenewalAndDeletionAreAllowed() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .deletedOn(null)
                        .licenceRegistration(null)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingMarkRegistration)));
        final var registrationId = existingMarkRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.deletable()).isTrue();
        assertThat(result.deleteBlockReason()).isNull();
        assertThat(result.deleteAlternativeRegistrationId()).isNull();
        assertThat(result.renewable()).isTrue();
        assertThat(result.renewBlockReason()).isNull();
        assertThat(result.renewAlternativeRegistrationId()).isNull();
    }
}
