package ch.admin.bazg.prezius.register.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {DatahubBusinessPartnerRestDtoMapperImpl.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DatahubBusinessPartnerRestDtoMapperTest {

    private final DatahubBusinessPartnerRestDtoMapper mapperUnderTest;


    private PersonRestDto createPerson(final String firstName, final String lastName) {
        return new PersonRestDto(firstName, lastName);
    }

    private CompanyRestDto createCompany(final String name) {
        return new CompanyRestDto(name, null, null);
    }

    @Test
    void whenBusinessPartnerTypeIs1_thenGetNameFromPerson() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "1",
                createPerson("first", "last"),
                null,
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language", null);

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getId()).isEqualTo("testId");
        assertThat(businessPartner.getName()).isEqualTo("first last");
        assertThat(businessPartner.getAddressStreet()).isEqualTo("street");
        assertThat(businessPartner.getAddressNumber()).isEqualTo("number");
        assertThat(businessPartner.getAddressZipCode()).isEqualTo("zip");
        assertThat(businessPartner.getAddressCity()).isEqualTo("city");
        assertThat(businessPartner.getAddressCountry()).isEqualTo("country");
        assertThat(businessPartner.getPhoneNumber()).isEqualTo("phoneNumber");
        assertThat(businessPartner.getEmail()).isEqualTo("email");
        assertThat(businessPartner.getCorrespondenceLanguage()).isEqualTo("language");
    }

    @Test
    void whenBusinessPartnerTypeIs1ButPersonIsNull_thenSetNameToEmpty() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "1",
                null,
                null,
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getName()).isEmpty();
        assertThat(businessPartner.getAddressStreet()).isEqualTo("street");
        assertThat(businessPartner.getAddressNumber()).isEqualTo("number");
        assertThat(businessPartner.getAddressZipCode()).isEqualTo("zip");
        assertThat(businessPartner.getAddressCity()).isEqualTo("city");
        assertThat(businessPartner.getAddressCountry()).isEqualTo("country");
        assertThat(businessPartner.getPhoneNumber()).isEqualTo("phoneNumber");
        assertThat(businessPartner.getEmail()).isEqualTo("email");
        assertThat(businessPartner.getCorrespondenceLanguage()).isEqualTo("language");
    }

    @Test
    void whenBusinessPartnerTypeIs2ButCompanyIsNull_thenSetNameToEmpty() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                null,
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getName()).isEmpty();
        assertThat(businessPartner.getAddressStreet()).isEqualTo("street");
        assertThat(businessPartner.getAddressNumber()).isEqualTo("number");
        assertThat(businessPartner.getAddressZipCode()).isEqualTo("zip");
        assertThat(businessPartner.getAddressCity()).isEqualTo("city");
        assertThat(businessPartner.getAddressCountry()).isEqualTo("country");
        assertThat(businessPartner.getPhoneNumber()).isEqualTo("phoneNumber");
        assertThat(businessPartner.getEmail()).isEqualTo("email");
        assertThat(businessPartner.getCorrespondenceLanguage()).isEqualTo("language");
    }

    @Test
    void whenBusinessPartnerTypeIs2AndCompanyNameIsPresent_thenGetNameFromCompany() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                createCompany("Company Name"),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getName()).isEqualTo("Company Name");
        assertThat(businessPartner.getAddressStreet()).isEqualTo("street");
        assertThat(businessPartner.getAddressNumber()).isEqualTo("number");
        assertThat(businessPartner.getAddressZipCode()).isEqualTo("zip");
        assertThat(businessPartner.getAddressCity()).isEqualTo("city");
        assertThat(businessPartner.getAddressCountry()).isEqualTo("country");
        assertThat(businessPartner.getPhoneNumber()).isEqualTo("phoneNumber");
        assertThat(businessPartner.getEmail()).isEqualTo("email");
        assertThat(businessPartner.getCorrespondenceLanguage()).isEqualTo("language");
    }

    @Test
    void whenCompanyContainsZxg004CompanyId_thenUidFieldsAreMapped() {
        final LocalDate uidValidFrom = LocalDate.now();
        final LocalDate shorterUidValidTo = LocalDate.of(2066, 6, 30);
        final LocalDate longerUidValidTo = LocalDate.of(2067, 6, 30);
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                new CompanyRestDto(
                        "Company Name",
                        null,
                        List.of(
                                new CompanyIdRestDto("ignored", "ZXG002", uidValidFrom, longerUidValidTo),
                                new CompanyIdRestDto("CHE-123.456.789", "ZXG004", uidValidFrom, shorterUidValidTo),
                                new CompanyIdRestDto("CHE-987.654.321", "ZXG004", uidValidFrom, longerUidValidTo)
                        )),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getUid()).isEqualTo("CHE-987.654.321");
        assertThat(businessPartner.getUidValidUntil()).isEqualTo(longerUidValidTo);
    }

    @Test
    void whenCompanyContainsZxg004CompanyIdWithPastValidFrom_thenUidFieldsAreMapped() {
        final LocalDate uidValidTo = LocalDate.of(2066, 6, 30);
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                new CompanyRestDto(
                        "Company Name",
                        null,
                        List.of(new CompanyIdRestDto("CHE-123.456.789", "ZXG004", LocalDate.now().minusDays(1), uidValidTo))),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getUid()).isEqualTo("CHE-123.456.789");
        assertThat(businessPartner.getUidValidUntil()).isEqualTo(uidValidTo);
    }

    @Test
    void whenCompanyContainsZxg004CompanyIdWithPastValidTo_thenUidFieldsAreNotMapped() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                new CompanyRestDto(
                        "Company Name",
                        null,
                        List.of(new CompanyIdRestDto("CHE-123.456.789", "ZXG004", LocalDate.of(2020, 1, 1), LocalDate.now().minusDays(1)))),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getUid()).isNull();
        assertThat(businessPartner.getUidValidUntil()).isNull();
    }

    @Test
    void whenCompanyContainsZxg004CompanyIdWithoutValidFrom_thenUidFieldsAreNotMapped() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                new CompanyRestDto(
                        "Company Name",
                        null,
                        List.of(new CompanyIdRestDto("CHE-123.456.789", "ZXG004", null, LocalDate.of(2066, 6, 30)))),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getUid()).isNull();
        assertThat(businessPartner.getUidValidUntil()).isNull();
    }

    @Test
    void whenCompanyContainsZxg004CompanyIdWithoutValidTo_thenUidFieldsAreNotMapped() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "2",
                null,
                new CompanyRestDto(
                        "Company Name",
                        null,
                        List.of(new CompanyIdRestDto("CHE-123.456.789", "ZXG004", LocalDate.now(), null))),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getUid()).isNull();
        assertThat(businessPartner.getUidValidUntil()).isNull();
    }

    @Test
    void whenBusinessPartnerTypeIsNot1Or2_thenSetNameToEmpty() {
        final DatahubBusinessPartnerRestDto businessPartnerRestDto = new DatahubBusinessPartnerRestDto(
                "testId",
                "0",
                createPerson("some", "person"),
                createCompany("some company"),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber",
                "email",
                "language",
                null
        );

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(businessPartnerRestDto));

        assertThat(businessPartner.getName()).isEmpty();
        assertThat(businessPartner.getAddressStreet()).isEqualTo("street");
        assertThat(businessPartner.getAddressNumber()).isEqualTo("number");
        assertThat(businessPartner.getAddressZipCode()).isEqualTo("zip");
        assertThat(businessPartner.getAddressCity()).isEqualTo("city");
        assertThat(businessPartner.getAddressCountry()).isEqualTo("country");
        assertThat(businessPartner.getPhoneNumber()).isEqualTo("phoneNumber");
        assertThat(businessPartner.getEmail()).isEqualTo("email");
        assertThat(businessPartner.getCorrespondenceLanguage()).isEqualTo("language");
    }

    @Test
    void whenBusinessPartnerTypeIs2_thenMapCompanyNameAndLegalFormAndLeavePersonFieldsNull() {
        final DatahubBusinessPartnerRestDto dto = new DatahubBusinessPartnerRestDto(
                "testId", "2", createPerson("ignored", "person"),
                new CompanyRestDto("Company Name", "AA", null),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber", "email", "language", null);

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(dto));

        assertThat(businessPartner.getName()).isEqualTo("Company Name");
        assertThat(businessPartner.getCompanyName()).isEqualTo("Company Name");
        assertThat(businessPartner.getLegalForm()).isEqualTo("AA");
        assertThat(businessPartner.getPersonFirstName()).isNull();
        assertThat(businessPartner.getPersonLastName()).isNull();
    }

    @Test
    void whenBusinessPartnerTypeIs1_thenMapPersonNamesAndLeaveCompanyFieldsNull() {
        final DatahubBusinessPartnerRestDto dto = new DatahubBusinessPartnerRestDto(
                "testId", "1", createPerson("first", "last"),
                new CompanyRestDto("ignored company", "AB", null),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber", "email", "language", null);

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(dto));

        assertThat(businessPartner.getName()).isEqualTo("first last");
        assertThat(businessPartner.getPersonFirstName()).isEqualTo("first");
        assertThat(businessPartner.getPersonLastName()).isEqualTo("last");
        assertThat(businessPartner.getCompanyName()).isNull();
        assertThat(businessPartner.getLegalForm()).isNull();
    }

    @Test
    void whenBusinessPartnerTypeIsNot1Or2_thenCompanyAndPersonFieldsAreNull() {
        final DatahubBusinessPartnerRestDto dto = new DatahubBusinessPartnerRestDto(
                "testId", "0", createPerson("some", "person"),
                new CompanyRestDto("some company", "BH", null),
                new AddressRestDto("street", "number", "zip", "city", "country"),
                "phoneNumber", "email", "language", null);

        final OnboardedBusinessPartner businessPartner = mapperUnderTest.toModel(
                new DatahubBusinessPartnerRestDtoMapper.Input(dto));

        assertThat(businessPartner.getCompanyName()).isNull();
        assertThat(businessPartner.getLegalForm()).isNull();
        assertThat(businessPartner.getPersonFirstName()).isNull();
        assertThat(businessPartner.getPersonLastName()).isNull();
    }

}
