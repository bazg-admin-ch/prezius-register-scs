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

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetLicenceRegistrationHandlerIT extends ITBase {

    private final GetLicenceRegistrationHandler handlerUnderTest;

    @Test
    void whenLicenceRegistrationExists_thenReturnIt() {
        final var businessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.companyName("Melterri Watches SA")));
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(b -> b
                .name("Rolex")
                .addressStreet1("street")
                .addressStreet2("number")
                .addressStreet3("1")
                .addressZipCode("3014")
                .addressCity("Bern")));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .shabSequenceNumber(37895)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().plusYears(2))));
        final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr
                .businessPartner(businessPartner)
                .shabSequenceNumber(24897)
                .licenceRegistration(existingLicenceRegistration)));
        final var changeLog = storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingLicenceRegistration)));
        final var registrationId = existingLicenceRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.licenceRegistration().getId()).isEqualTo(registrationId);
        assertThat(result.businessPartner().getName()).isEqualTo(existingLegacyOwner.getName());
        assertThat(result.businessPartner().getBusinessType()).isEqualTo(existingLegacyOwner.getBusinessType());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingLegacyOwner.getAddressCity());
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo(existingLegacyOwner.getAddressStreetAndNumber());
        assertThat(result.businessPartner().getAddressCountry()).isEqualTo(existingLegacyOwner.getAddressCountry());
        assertThat(result.registrationStatus()).isEqualTo(existingLicenceRegistration.getStatus());
        assertThat(result.changeLogs()).isNotEmpty();
        assertThat(result.changeLogs().getFirst().getId()).usingRecursiveComparison().isEqualTo(changeLog.getId());
        assertThat(result.markRegistrations().getFirst().markRegistration().getId()).isEqualTo(markRegistration.getId());
        assertThat(result.markRegistrations().getFirst().businessPartnerName()).isEqualTo("Melterri Watches SA");
        assertThat(result.markRegistrations().getFirst().imageUrl()).isEqualTo(URI.create("http://localhost:4290/public-api/mark-images/RESPONSIBILITY_MARK/24897"));
    }

    @Test
    void whenNoDocumentIdProvided_thenReturnEmptyURLs() {
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(licenceRegistrationBuilder ->
                                                                                                                    licenceRegistrationBuilder.pdfDocumentId(null)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingLicenceRegistration)));
        final var registrationId = existingLicenceRegistration.getId();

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
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        storageHelper.store(LegacyOwnerGenerator.generate());
        final UUID publicationId = UUID.randomUUID();
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .publicationId(publicationId)
                .publicationNumber("405-FEDE0001-000001")));

        final var result = handlerUnderTest.get(existingLicenceRegistration.getId());

        assertThat(result.shabPublicationDeeplink()).isEqualTo("https://preview.epublication.ch/announcements/" + publicationId);
        assertThat(result.publicationNumber()).isEqualTo("405-FEDE0001-000001");
    }

    @Test
    void whenNoPublicationData_thenReturnNoDeeplinkAndNoPublicationNumber() {
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .publicationId(null)
                .publicationNumber(null)));

        final var result = handlerUnderTest.get(existingLicenceRegistration.getId());

        assertThat(result.shabPublicationDeeplink()).isNull();
        assertThat(result.publicationNumber()).isNull();
    }

    @Test
    void whenRegistrationDoesNotExist_thenThrowException() {
        final var id = UUID.randomUUID();

        assertThrows(RegistrationNotFoundException.class, () -> handlerUnderTest.get(id));
    }

    @Test
    void whenActiveMeltersLicenceExists_thenRenewalAndDeletionAreAllowed() {
        storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.deletedOn(null)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.registration(existingLicenceRegistration)));
        final var registrationId = existingLicenceRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.deletable()).isTrue();
        assertThat(result.deleteBlockReason()).isNull();
        assertThat(result.deleteAlternativeRegistrationId()).isNull();
        assertThat(result.renewable()).isTrue();
        assertThat(result.renewBlockReason()).isNull();
        assertThat(result.renewAlternativeRegistrationId()).isNull();
    }
}
