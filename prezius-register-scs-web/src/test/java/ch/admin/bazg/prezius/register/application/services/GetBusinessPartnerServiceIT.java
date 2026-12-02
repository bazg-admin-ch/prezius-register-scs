package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.OnboardedBusinessPartnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class GetBusinessPartnerServiceIT extends ITBase {

    private final GetBusinessPartnerService serviceUnderTest;

    @Test
    void whenRegistrationExistsWithLegacyOwnerId_thenReturnLegacyOwner() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(b -> b
                .name("Rolex")
                .addressStreet1("street")
                .addressStreet2("number")
                .addressStreet3("1")
                .addressZipCode("3014")
                .addressCity("Bern")));
        final var registration = RegistrationGenerator.generateAsMark(b -> b.legacyOwner(existingLegacyOwner).businessPartner(null));

        final var result = serviceUnderTest.getByRegistration(registration);

        assertThat(result.getTechnicalId()).isEqualTo(existingLegacyOwner.getId().toString());
        assertThat(result.getName()).isEqualTo(existingLegacyOwner.getName());
    }

    @Test
    void whenRegistrationExistsWithOnboardedBusinessPartnerId_thenReturnOnboardedBusinessPartner() {
        final var existingBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.companyName("Other")));
        final var registration = RegistrationGenerator.generateAsLicence(b -> b.businessPartner(existingBusinessPartner).legacyOwner(null));

        final var result = serviceUnderTest.getByRegistration(registration);

        assertThat(result.getTechnicalId()).isEqualTo(existingBusinessPartner.getId());
        assertThat(result.getName()).isEqualTo(existingBusinessPartner.getName());
    }

    @Test
    void whenRegistrationExistsWithBothLegacyOwnerIdAndOnboardedBusinessPartnerId_thenReturnOnboardedBusinessPartner() {
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());
        final var existingBusinessPartner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.companyName("Other")));
        final var registration = RegistrationGenerator.generateAsLicence(b -> b.businessPartner(existingBusinessPartner).legacyOwner(existingLegacyOwner));

        final var result = serviceUnderTest.getByRegistration(registration);

        assertThat(result.getTechnicalId()).isEqualTo(existingBusinessPartner.getId());
        assertThat(result.getName()).isEqualTo(existingBusinessPartner.getName());
    }

}