package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetRegistrationHandlerIT extends ITBase {

    private final GetRegistrationHandler handlerUnderTest;

    @Test
    void whenMarkRegistrationExistsWithLegacyOwner_thenReturnAndGenerateImageUrl() {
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
                        .expiresOn(LocalDate.now().plusYears(2))));
        final var registrationId = existingMarkRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.registration().getId()).isEqualTo(registrationId);
        assertThat(result.registration().getRegisteredOn()).isEqualTo(existingMarkRegistration.getRegisteredOn());
        assertThat(result.businessPartner().getName()).isEqualTo(existingLegacyOwner.getName());
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo("street number 1");
        assertThat(result.businessPartner().getAddressZipCode()).isEqualTo(existingLegacyOwner.getAddressZipCode());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingLegacyOwner.getAddressCity());
        assertThat(result.registrationStatus()).isEqualTo(RegistrationStatus.ACTIVE);
        assertThat(result.imageUrl()).isEqualTo("/public-api/mark-images/RESPONSIBILITY_MARK/37895");
        assertThat(result.registrationUrl()).isEqualTo("http://localhost:4290/views/mark-registrations/" + registrationId);
    }

    @Test
    void whenLicenceRegistrationExistsWithLegacyOwner_thenReturnAndWithImageUrlNull() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(b -> b
                        .name("Breitling")
                        .addressStreet1("strasse")
                        .addressStreet2("nr")
                        .addressStreet3("4")
                        .addressZipCode("4001")
                        .addressCity("Basel")));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .legacyOwner(existingLegacyOwner)
                        .businessPartner(null)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().plusYears(2))));
        final var registrationId = existingLicenceRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.registration().getId()).isEqualTo(registrationId);
        assertThat(result.registration().getRegisteredOn()).isEqualTo(existingLicenceRegistration.getRegisteredOn());
        assertThat(result.businessPartner().getName()).isEqualTo(existingLegacyOwner.getName());
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo("strasse nr 4");
        assertThat(result.businessPartner().getAddressZipCode()).isEqualTo(existingLegacyOwner.getAddressZipCode());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingLegacyOwner.getAddressCity());
        assertThat(result.registrationStatus()).isEqualTo(RegistrationStatus.ACTIVE);
        assertThat(result.imageUrl()).isNull();
        assertThat(result.registrationUrl()).isEqualTo("http://localhost:4290/views/licence-registrations/" + registrationId);
    }

    @Test
    void whenMarkRegistrationExistsWithOnboardedBusinessPartner_thenReturnAndGenerateImageUrl() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(b -> b.name("LegacyOwner")));
        final var existingBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b
                        .addressStreet("street")
                        .addressNumber("3")
                        .addressZipCode("3014")
                        .addressCity("Bern")));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .shabSequenceNumber(345)
                        .businessPartner(existingBusinessPartner)
                        .legacyOwner(existingLegacyOwner)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().plusYears(2))));
        final var registrationId = existingMarkRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.registration().getId()).isEqualTo(registrationId);
        assertThat(result.registration().getRegisteredOn()).isEqualTo(existingMarkRegistration.getRegisteredOn());
        assertThat(result.businessPartner().getName()).isEqualTo("Rolex");
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo("street 3");
        assertThat(result.businessPartner().getAddressZipCode()).isEqualTo(existingBusinessPartner.getAddressZipCode());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingBusinessPartner.getAddressCity());
        assertThat(result.registrationStatus()).isEqualTo(RegistrationStatus.ACTIVE);
        assertThat(result.imageUrl()).isEqualTo("/public-api/mark-images/RESPONSIBILITY_MARK/345");
        assertThat(result.registrationUrl()).isEqualTo("http://localhost:4290/views/mark-registrations/" + registrationId);
    }

    @Test
    void whenLicenceRegistrationExistsWithOnboardedBusinessPartner_thenReturnAndWithImageUrlNull() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b
                .companyName(null)
                .legalForm(null)
                .personFirstName("Jean")
                .personLastName("Dupont")
                .addressStreet("street")
                .addressNumber("4")
                .addressZipCode("4001")
                .addressCity("Basel")));
        final var existingLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(
                b -> b
                        .businessPartner(existingBusinessPartner)
                        .legacyOwner(existingLegacyOwner)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().plusYears(2))));

        final var registrationId = existingLicenceRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.registration().getId()).isEqualTo(registrationId);
        assertThat(result.registration().getRegisteredOn()).isEqualTo(existingLicenceRegistration.getRegisteredOn());
        assertThat(result.businessPartner().getName()).isEqualTo("Jean Dupont");
        assertThat(result.businessPartner().getAddressStreetAndNumber()).isEqualTo("street 4");
        assertThat(result.businessPartner().getAddressZipCode()).isEqualTo(existingBusinessPartner.getAddressZipCode());
        assertThat(result.businessPartner().getAddressCity()).isEqualTo(existingBusinessPartner.getAddressCity());
        assertThat(result.registrationStatus()).isEqualTo(RegistrationStatus.ACTIVE);
        assertThat(result.imageUrl()).isNull();
        assertThat(result.registrationUrl()).isEqualTo("http://localhost:4290/views/licence-registrations/" + registrationId);
    }

    @Test
    void whenMarkRegistrationIsExpired_thenReturnRegistrationStatusInactive() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                b -> b
                        .legacyOwner(existingLegacyOwner)
                        .deletedOn(null)
                        .expiresOn(LocalDate.now().minusDays(2))));
        final var registrationId = existingMarkRegistration.getId();

        final var result = handlerUnderTest.get(registrationId);

        assertThat(result.registration().getId()).isEqualTo(registrationId);
        assertThat(result.registrationStatus()).isEqualTo(RegistrationStatus.INACTIVE);
    }

    @Test
    void whenRegistrationDoesNotExist_thenThrowException() {
        final var id = UUID.randomUUID();

        assertThrows(RegistrationNotFoundException.class, () -> handlerUnderTest.get(id));
    }
}
