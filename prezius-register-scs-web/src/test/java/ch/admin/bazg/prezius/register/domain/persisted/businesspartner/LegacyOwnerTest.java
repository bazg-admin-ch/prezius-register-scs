package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyOwnerTest {

    @Test
    void createFromLegacyData_whenCalled_thenObjectIsCreated() {
        final long legacySequenceNumber = 34L;
        final var name = "Rolex";
        final var addressStreet1 = "Rue de la Rochette";
        final var addressStreet2 = "1234";
        final var addressStreet3 = "Apartment 1";
        final var addressZipCode = "1234";
        final var addressCity = "Rochefort";
        final var addressCountry = "CH";
        final var phoneNumber1 = "0123456789";
        final var phoneNumber2 = "457655444";
        final var phoneNumberInternational = "+410123456789";
        final var email = "office@rolex.ch";
        final var correspondenceLanguage = "fr";
        final var contactPerson = "John Doe";
        final var businessType = "Watchmaker";
        final var remark = "Former street: abc";
        final var createdOn = LocalDate.now().minusDays(2);
        final var modifiedOn = LocalDate.now().minusDays(1);

        final var created = LegacyOwner.createFromLegacyData(
                legacySequenceNumber,
                name, addressStreet1,
                addressStreet2, addressStreet3,
                addressZipCode, addressCity,
                addressCountry, phoneNumber1,
                phoneNumber2, phoneNumberInternational,
                email, correspondenceLanguage,
                contactPerson, businessType,
                remark, createdOn, modifiedOn);

        assertThat(created.getLegacySequenceNumber()).isEqualTo(legacySequenceNumber);
        assertThat(created.getName()).isEqualTo(name);
        assertThat(created.getAddressStreet1()).isEqualTo(addressStreet1);
        assertThat(created.getAddressStreet2()).isEqualTo(addressStreet2);
        assertThat(created.getAddressStreet3()).isEqualTo(addressStreet3);
        assertThat(created.getAddressZipCode()).isEqualTo(addressZipCode);
        assertThat(created.getAddressCity()).isEqualTo(addressCity);
        assertThat(created.getAddressCountry()).isEqualTo(addressCountry);
        assertThat(created.getPhoneNumber1()).isEqualTo(phoneNumber1);
        assertThat(created.getPhoneNumber2()).isEqualTo(phoneNumber2);
        assertThat(created.getPhoneNumberInternational()).isEqualTo(phoneNumberInternational);
        assertThat(created.getEmail()).isEqualTo(email);
        assertThat(created.getCorrespondenceLanguage()).isEqualTo(correspondenceLanguage);
        assertThat(created.getContactPerson()).isEqualTo(contactPerson);
        assertThat(created.getBusinessType()).isEqualTo(businessType);
        assertThat(created.getRemark()).isEqualTo(remark);
        assertThat(created.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(created.getModifiedAt()).isEqualTo(modifiedOn.atStartOfDay());
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenLegacyOwnerIsUpdated() {
        final long legacySequenceNumber = 34L;
        final LocalDateTime originalCreatedAt = LocalDateTime.now().minusYears(1);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(legacySequenceNumber).createdAt(originalCreatedAt));
        final var name = "Updated Rolex";
        final var addressStreet1 = "Updated Rue de la Rochette";
        final var addressStreet2 = "Updated 1234";
        final var addressStreet3 = "Updated Apartment 1";
        final var addressZipCode = "Updated 1234";
        final var addressCity = "Updated Rochefort";
        final var addressCountry = "Updated CH";
        final var phoneNumber1 = "Updated 0123456789";
        final var phoneNumber2 = "Updated 457655444";
        final var phoneNumberInternational = "Updated +410123456789";
        final var email = "Updated office@rolex.ch";
        final var correspondenceLanguage = "Updated fr";
        final var contactPerson = "Updated John Doe";
        final var businessType = "Updated Watchmaker";
        final var remark = "Updated Former street: abc";
        final var modifiedAt = LocalDate.now().minusMonths(3);

        legacyOwner.synchronizeWithLegacyData(
                name, addressStreet1,
                addressStreet2, addressStreet3,
                addressZipCode, addressCity,
                addressCountry, phoneNumber1,
                phoneNumber2, phoneNumberInternational,
                email, correspondenceLanguage,
                contactPerson, businessType,
                remark, modifiedAt);

        assertThat(legacyOwner.getLegacySequenceNumber()).isEqualTo(legacySequenceNumber);
        assertThat(legacyOwner.getName()).isEqualTo(name);
        assertThat(legacyOwner.getAddressStreet1()).isEqualTo(addressStreet1);
        assertThat(legacyOwner.getAddressStreet2()).isEqualTo(addressStreet2);
        assertThat(legacyOwner.getAddressStreet3()).isEqualTo(addressStreet3);
        assertThat(legacyOwner.getAddressZipCode()).isEqualTo(addressZipCode);
        assertThat(legacyOwner.getAddressCity()).isEqualTo(addressCity);
        assertThat(legacyOwner.getAddressCountry()).isEqualTo(addressCountry);
        assertThat(legacyOwner.getPhoneNumber1()).isEqualTo(phoneNumber1);
        assertThat(legacyOwner.getPhoneNumber2()).isEqualTo(phoneNumber2);
        assertThat(legacyOwner.getPhoneNumberInternational()).isEqualTo(phoneNumberInternational);
        assertThat(legacyOwner.getEmail()).isEqualTo(email);
        assertThat(legacyOwner.getCorrespondenceLanguage()).isEqualTo(correspondenceLanguage);
        assertThat(legacyOwner.getContactPerson()).isEqualTo(contactPerson);
        assertThat(legacyOwner.getBusinessType()).isEqualTo(businessType);
        assertThat(legacyOwner.getRemark()).isEqualTo(remark);
        assertThat(legacyOwner.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(legacyOwner.getModifiedAt()).isEqualTo(modifiedAt.atStartOfDay());
    }

    @Test
    void updateMatchedBusinessPartner_whenCalled_updateValue() {
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.matchedBusinessPartner(null));
        final var businessPartner = OnboardedBusinessPartnerGenerator.generate();

        legacyOwner.updateMatchedBusinessPartner(businessPartner);

        assertThat(legacyOwner.getMatchedBusinessPartner()).isSameAs(businessPartner);
    }

    @Test
    void isMatched_whenMatchedBusinessPartnerIsSet_thenReturnTrue() {
        final var matchedBp = OnboardedBusinessPartnerGenerator.generate();
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.matchedBusinessPartner(matchedBp));
        assertThat(legacyOwner.isMatched()).isTrue();
    }

    @Test
    void isMatched_whenMatchedBusinessPartnerIsNotSet_thenReturnFalse() {
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.matchedBusinessPartner(null));
        assertThat(legacyOwner.isMatched()).isFalse();
    }

    @Test
    void getTechnicalId() throws IllegalAccessException {
        final var id = UUID.randomUUID();
        final var legacyOwner = LegacyOwnerGenerator.generate();
        FieldUtils.writeField(legacyOwner, "id", id, true);
        assertThat(legacyOwner.getTechnicalId()).isEqualTo(id.toString());
    }


    @ParameterizedTest(name = "When street1 = {0}, street2 = {1}, street3 = {2}, then return = {3}")
    @MethodSource("provideGetAddressStreetInput")
    void getAddressStreet(final String street1, final String street2, final String street3, final String expectedStreet) {
        final var legacyOwner = LegacyOwnerGenerator.generate(
                lo -> lo
                        .addressStreet1(street1)
                        .addressStreet2(street2)
                        .addressStreet3(street3));

        assertThat(legacyOwner.getAddressStreetAndNumber()).isEqualTo(expectedStreet);
    }

    private static Stream<Arguments> provideGetAddressStreetInput() {
        return Stream.of(
                Arguments.of("Street", "1", "Apt.B", "Street 1 Apt.B"),
                Arguments.of("Main Street", null, null, "Main Street"),
                Arguments.of("Other Street", "5", null, "Other Street 5"),
                Arguments.of("Other Street", "  ", "89", "Other Street 89"),
                Arguments.of("Side Street", null, "B", "Side Street B"),
                Arguments.of(null, "1", "B", "1 B"),
                Arguments.of(null, null, null, "")
                        );
    }
}