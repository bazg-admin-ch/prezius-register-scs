package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class OnboardedBusinessPartnerTest {

    @Test
    void createNew_whenCalled_thenObjectIsCreated() {
        final var id = "1234";
        final var addressStreet = "Rue de la Rochette";
        final var addressStreetNumber = "5b";
        final var addressZipCode = "1234";
        final var addressCity = "Rochefort";
        final var addressCountry = "CH";
        final var phoneNumber = "0123456789";
        final var email = "office@rolex.ch";
        final var correspondenceLanguage = "fr";
        final var uid = "CHE-123.456.789";
        final var uidValidUntil = LocalDate.of(2026, 6, 30);

        final var created = OnboardedBusinessPartner.createNew(
                id,
                addressStreet, addressStreetNumber,
                addressZipCode, addressCity,
                addressCountry, phoneNumber,
                email, correspondenceLanguage,
                uid, uidValidUntil,
                "Rolex SA", "Jean", "Dupont", "AA");

        assertThat(created.getId()).isEqualTo( id);
        assertThat(created.getAddressStreet()).isEqualTo(addressStreet);
        assertThat(created.getAddressNumber()).isEqualTo(addressStreetNumber);
        assertThat(created.getAddressZipCode()).isEqualTo(addressZipCode);
        assertThat(created.getAddressCity()).isEqualTo(addressCity);
        assertThat(created.getAddressCountry()).isEqualTo(addressCountry);
        assertThat(created.getPhoneNumber()).isEqualTo(phoneNumber);
        assertThat(created.getEmail()).isEqualTo(email);
        assertThat(created.getCorrespondenceLanguage()).isEqualTo(correspondenceLanguage);
        assertThat(created.getUid()).isEqualTo(uid);
        assertThat(created.getUidValidUntil()).isEqualTo(uidValidUntil);
        assertThat(created.getCompanyName()).isEqualTo("Rolex SA");
        assertThat(created.getPersonFirstName()).isEqualTo("Jean");
        assertThat(created.getPersonLastName()).isEqualTo("Dupont");
        assertThat(created.getLegalForm()).isEqualTo("AA");
    }

    @ParameterizedTest
    @CsvSource({
            "Rolex SA, Jean, Dupont, Rolex SA",
            ", 'Jean Pierre', Du Pont, Jean Pierre Du Pont",
            "'  ', Jean, Dupont, Jean Dupont",
            ", Jean, , ''",
            ", , , ''"
    })
    void givenStructuredNames_whenReadingName_thenDeriveDisplayName(final String companyName, final String firstName, final String lastName,
                                                                    final String expectedName) {
        final var partner = OnboardedBusinessPartner.builder()
                .companyName(companyName).personFirstName(firstName).personLastName(lastName).build();

        assertThat(partner.getName()).isEqualTo(expectedName);
    }

    @ParameterizedTest(name = "When id = {0}, then return {1}")
    @MethodSource("provideGetTechnicalIdInput")
    void getTechnicalId(final String id, final String expectedTechnicalId) {
        final var onboardedBusinessPartner = OnboardedBusinessPartnerGenerator.generate(lo -> lo.id(id));
        assertThat(onboardedBusinessPartner.getTechnicalId()).isEqualTo(expectedTechnicalId);
    }

    private static Stream<Arguments> provideGetTechnicalIdInput() {
        return Stream.of(
                Arguments.of("1234", "1234"),
                Arguments.of(null, null)
                        );
    }

    @ParameterizedTest(name = "When street1 = {0}, street2 = {1}, street3 = {2}, then return = {3}")
    @MethodSource("provideGetAddressStreetInput")
    void getAddressStreet(final String street, final String number, final String expectedStreet) {
        final var legacyOwner = OnboardedBusinessPartnerGenerator.generate(
                lo -> lo
                        .addressStreet(street)
                        .addressNumber(number));

        assertThat(legacyOwner.getAddressStreetAndNumber()).isEqualTo(expectedStreet);
    }

    private static Stream<Arguments> provideGetAddressStreetInput() {
        return Stream.of(
                Arguments.of("Street", "1", "Street 1"),
                Arguments.of("Main Street", null, "Main Street"),
                Arguments.of("Other Street", "  ", "Other Street"),
                Arguments.of(null, "1", "1"),
                Arguments.of(null, null, "")
                        );
    }

}