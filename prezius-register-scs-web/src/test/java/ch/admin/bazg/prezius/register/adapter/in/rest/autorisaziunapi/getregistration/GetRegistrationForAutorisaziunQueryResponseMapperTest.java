package ch.admin.bazg.prezius.register.adapter.in.rest.autorisaziunapi.getregistration;

import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationForAutorisaziunPublicResponseDto;
import ch.admin.bazg.prezius.register.publicapi.model.RegistrationDetailType;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetRegistrationForAutorisaziunQueryResponseMapperTest {

    private final GetRegistrationForAutorisaziunQueryResponseMapper mapperUnderTest = Mappers.getMapper(GetRegistrationForAutorisaziunQueryResponseMapper.class);

    @ParameterizedTest
    @CsvSource({"myCompany, , , myCompany", ", Jean Pierre, Du Pont, Jean Pierre Du Pont"})
    void givenCompanyOrPersonPartner_whenMappingRegistration_thenMapAllFieldsCorrectly(
            final String companyName, final String firstName, final String lastName, final String expectedName) {
        // given
        final LocalDate validFrom = LocalDate.of(2025, 10, 10);
        final LocalDate expiresOn = LocalDate.of(2026, 10, 10);
        final String businessPartnerId = "0123456789";
        final String zipCode = "3000";
        final String country = "CH";
        final RegistrationStatus status = RegistrationStatus.ACTIVE;
        final String imageUrl = "https://example.com/image.png";
        final String registrationUrl = "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020";

        final Registration registration = RegistrationGenerator.generateAsMark(
                b -> b
                        .markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)
                        .validFrom(validFrom)
                        .expiresOn(expiresOn));
        final BusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(
                b -> b
                        .id(businessPartnerId)
                        .companyName(companyName)
                        .personFirstName(firstName)
                        .personLastName(lastName)
                        .addressZipCode(zipCode)
                        .addressCountry(country));

        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                businessPartner,
                status,
                imageUrl,
                registrationUrl);

        // when
        final GetRegistrationForAutorisaziunPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getBusinessId()).isEqualTo(registration.getBusinessId());
        assertThat(result.getRegistrationDetailType()).isEqualTo(RegistrationDetailType.COLLECTIVE_RESPONSIBILITY_MARK);
        assertThat(result.getValidFrom()).isEqualTo(validFrom);
        assertThat(result.getExpiresOn()).isEqualTo(expiresOn);
        assertThat(result.getBusinessPartner().getId()).isEqualTo(businessPartnerId);
        assertThat(result.getBusinessPartner().getName()).isEqualTo(expectedName);
        assertThat(result.getBusinessPartner().getPostalCode()).isEqualTo(zipCode);
        // when postalcode is 4 digits and country is empty, ISO code should default to "CH"
        assertThat(result.getBusinessPartner().getCountryIsoCode()).isEqualTo("CH");
        assertThat(result.getActive()).isTrue();
    }

    @Test
    void whenBusinessPartnerIsNull_thenBusinessPartnerShouldBeNull() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence();
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationForAutorisaziunPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getBusinessId()).isEqualTo(registration.getBusinessId());
        assertThat(result.getRegistrationDetailType()).isEqualTo(RegistrationDetailType.MELTERS_LICENCE);
        assertThat(result.getBusinessPartner()).isNull();
    }

    @Test
    void whenBusinessPartnerIsLegacyOwner_thenBusinessPartnerShouldBeNull() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence();

        final BusinessPartner legacyOwner = LegacyOwnerGenerator.generate(b -> b
                .name("Legacy Owner")
                .addressZipCode("1234")
                .addressCountry(null));

        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                legacyOwner,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationForAutorisaziunPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getBusinessId()).isEqualTo(registration.getBusinessId());
        assertThat(result.getRegistrationDetailType()).isEqualTo(RegistrationDetailType.MELTERS_LICENCE);
        assertThat(result.getRegistrationDetailType()).isEqualTo(RegistrationDetailType.MELTERS_LICENCE);
        assertThat(result.getBusinessPartner()).isNotNull();
        assertThat(result.getBusinessPartner().getId()).isNull();
        assertThat(result.getBusinessPartner().getCountryIsoCode()).isEqualTo("CH");
        assertThat(result.getBusinessPartner().getPostalCode()).isEqualTo("1234");
    }

    @Test
    void whenExpiresOnIsNull_thenDefaultDateIsReturned() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.expiresOn(null));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationForAutorisaziunPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getExpiresOn()).isEqualTo(LocalDate.of(2999, 12, 31));
    }

    @Test
    void whenExpiresOnIsSet_thenSetValueIsReturned() {
        // given
        final LocalDate expiresOn = LocalDate.of(2030, 6, 15);
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.expiresOn(expiresOn));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationForAutorisaziunPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getExpiresOn()).isEqualTo(expiresOn);
    }

    @Test
    void whenDomainDetailTypeIsNull_thenDtoDetailTypeShouldBeNull() {
        // given

        // when
        final RegistrationDetailType detailType = mapperUnderTest.toDetailType(null);

        // then
        assertThat(detailType).isNull();
    }

    @Test
    void whenDomainStatusIsActive_thenDtoStatusIsActive() {
        // given

        // when
        final boolean detailType = mapperUnderTest.toActive(RegistrationStatus.ACTIVE);

        // then
        assertThat(detailType).isTrue();
    }

    @Test
    void whenDomainStatusIsInactive_thenDtoStatusIsNotActive() {
        // given

        // when
        final boolean detailType = mapperUnderTest.toActive(RegistrationStatus.INACTIVE);

        // then
        assertThat(detailType).isFalse();
    }

    @ParameterizedTest
    @EnumSource(MarkType.class)
    @EnumSource(LicenceType.class)
    void whenAbstractRegistrationTypeGiven_thenMappingToRegistrationDetailTypeIsCorrect(final ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType subType) {
        Assertions.assertThatCode(() -> mapperUnderTest.toDetailType(subType)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @EnumSource(AgreementType.class)
    void whenNoMarkTypeOrLicenceTypeProvided_thenExceptionIsThrown(final AgreementType agreementType) {
        Assertions.assertThat(mapperUnderTest.toDetailType(agreementType)).isNull();
    }

    @ParameterizedTest
    @MethodSource("dataFromMatchedBusinessPartners")
    void toIsoCountryCode_whenDataFromMatchedBPAndEntriesMatch_thenReturnIsoCodes(final String addressCountry, final String expectedIsoCode) {
        Assertions.assertThat(mapperUnderTest.toIsoCountryCode("1234", addressCountry, "bpid")).isEqualTo(expectedIsoCode);
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/legacy_owner.csv")
    void toIsoCountryCode_whenEntriesMatch_thenReturnIsoCodes(final String addressZipCode, final String addressCountry, final String expectedIsoCode) {
        Assertions.assertThat(mapperUnderTest.toIsoCountryCode(addressZipCode, addressCountry, "bpid")).isEqualTo(expectedIsoCode);
    }

    @ParameterizedTest
    @MethodSource("notAllowedCountryCombinations")
    void toIsoCountryCode_whenEntriesDoNotMatch_thenThrowException(final String addressZipCode, final String addressCountry, final Class<Exception> expectedException) {
        assertThrows(expectedException, () -> mapperUnderTest.toIsoCountryCode(addressZipCode, addressCountry, "bpid"));
    }

    private static Stream<Arguments> dataFromMatchedBusinessPartners() {
        return Stream.of(
                Arguments.of("DE", "DE"),
                Arguments.of("FR", "FR"),
                Arguments.of("CH", "CH"),
                Arguments.of("IT", "IT")
        );
    }

    private static Stream<Arguments> notAllowedCountryCombinations() {
        return Stream.of(
                Arguments.of(null, null, IllegalArgumentException.class),
                Arguments.of(null, "", IllegalArgumentException.class),
                Arguments.of("", "", IllegalArgumentException.class),
                Arguments.of("123", null, IllegalStateException.class),
                Arguments.of("XX", "unknown", IllegalStateException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("postalCodeSanitizationTestData")
    void sanitizePostalCode_whenPostalCodeWithCountryPrefix_thenRemovePrefix(final String input, final String expected) {
        Assertions.assertThat(mapperUnderTest.sanitizePostalCode(input)).isEqualTo(expected);
    }

    private static Stream<Arguments> postalCodeSanitizationTestData() {
        return Stream.of(
                Arguments.of("DE-12345", "12345"),
                Arguments.of("DE-28199", "28199"),
                Arguments.of("FR-25140", "25140"),
                Arguments.of("IT-00186", "00186"),
                Arguments.of("AT-9220", "9220"),
                Arguments.of("CH-3000", "3000"),
                Arguments.of("US-10022", "10022"),
                Arguments.of("GB-SW5 9DP", "SW5 9DP"),
                Arguments.of("NL-7126 AX", "7126 AX"),
                Arguments.of("3000", "3000"),
                Arguments.of("12345", "12345"),
                Arguments.of("", ""),
                Arguments.of(null, null),
                Arguments.of("DE-", ""),
                Arguments.of("XX-12345", "XX-12345"),
                Arguments.of("D-12345", "D-12345"),
                Arguments.of("ABC-12345", "ABC-12345")
        );
    }

    @Test
    void whenLegacyOwnerWithCountryPrefixInPostalCode_thenPostalCodeIsSanitized() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence();
        final BusinessPartner legacyOwner = LegacyOwnerGenerator.generate(b -> b
                .name("Legacy Owner")
                .addressZipCode("DE-12345")
                .addressCountry("Deutschland"));

        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                legacyOwner,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationForAutorisaziunPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getBusinessPartner()).isNotNull();
        assertThat(result.getBusinessPartner().getPostalCode()).isEqualTo("12345");
        assertThat(result.getBusinessPartner().getCountryIsoCode()).isEqualTo("DE");
    }
}
