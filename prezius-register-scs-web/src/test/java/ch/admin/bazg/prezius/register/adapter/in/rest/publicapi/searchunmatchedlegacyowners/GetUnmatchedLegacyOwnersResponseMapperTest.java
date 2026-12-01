package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.searchunmatchedlegacyowners;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;

class GetUnmatchedLegacyOwnersResponseMapperTest {

    private final GetUnmatchedLegacyOwnersResponseMapper mapperUnderTest = Mappers.getMapper(GetUnmatchedLegacyOwnersResponseMapper.class);

    @Test
    void shouldMapAllFieldsCorrectly() {
        // given
        final Registration registration = RegistrationGenerator.generateAsMark(
                markRegistrationBuilder -> markRegistrationBuilder
                        .shabSequenceNumber(12345L)
                        .businessId("a business id")
                        .markType(MarkType.RESPONSIBILITY_MARK)
                        .registeredOn(LocalDate.now())
                        .deletedOn(null));
        final var legacyOwner = LegacyOwnerGenerator.generate(legacyOwnerBuilder -> legacyOwnerBuilder
                .name("a name")
                .addressStreet1("a street 1")
                .addressStreet2("a street 2")
                .addressStreet3("a street 3")
                .addressCity("a city")
                .addressCountry("a country")
                .addressZipCode("a zip code")
                .phoneNumber1("a phone number1")
                .phoneNumber2("a phone number2")
                .email("an email")
                .registrations(List.of(registration)));

        // when
        final var result = mapperUnderTest.toResponseDto(100, 5, 10, List.of(legacyOwner));

        // then
        assertThat(result).isNotNull();
        assertThat(result.getTotalCount()).isEqualTo(100);
        assertThat(result.getPageIndex()).isEqualTo(5);
        assertThat(result.getPageSize()).isEqualTo(10);
        assertThat(result.getItems()).hasSize(1);
        assertWith(result.getItems().getFirst(), legacyOwnerDto -> {
            assertThat(legacyOwnerDto.getId()).isEqualTo(legacyOwner.getId().toString());
            assertThat(legacyOwnerDto.getName()).isEqualTo(legacyOwner.getName());
            assertThat(legacyOwnerDto.getAddressStreet1()).isEqualTo(legacyOwner.getAddressStreet1());
            assertThat(legacyOwnerDto.getAddressStreet2()).isEqualTo(legacyOwner.getAddressStreet2());
            assertThat(legacyOwnerDto.getAddressStreet3()).isEqualTo(legacyOwner.getAddressStreet3());
            assertThat(legacyOwnerDto.getCity()).isEqualTo(legacyOwner.getAddressCity());
            assertThat(legacyOwnerDto.getCountry()).isEqualTo(legacyOwner.getAddressCountry());
            assertThat(legacyOwnerDto.getZipcode()).isEqualTo(legacyOwner.getAddressZipCode());
            assertThat(legacyOwnerDto.getPhoneNumber1()).isEqualTo(legacyOwner.getPhoneNumber1());
            assertThat(legacyOwnerDto.getPhoneNumber2()).isEqualTo(legacyOwner.getPhoneNumber2());
            assertThat(legacyOwnerDto.getPhoneNumberInternational()).isEqualTo(legacyOwner.getPhoneNumberInternational());
            assertThat(legacyOwnerDto.getEmail()).isEqualTo(legacyOwner.getEmail());
            assertThat(legacyOwnerDto.getRegistrations()).hasSize(1);
            assertWith(legacyOwnerDto.getRegistrations().getFirst(), registrationDto -> {
                assertThat(registrationDto.getId()).isEqualTo(registration.getId().toString());
                assertThat(registrationDto.getShabSequenceNumber()).isEqualTo(Long.toString(registration.getShabSequenceNumber()));
                assertThat(registrationDto.getBusinessId()).isEqualTo(registration.getBusinessId());
                assertThat(registrationDto.getType()).isEqualTo(registration.getType().toString());
                assertThat(registrationDto.getSubType()).isEqualTo(registration.getDetailType().toString());
                assertThat(registrationDto.getRegisteredOn()).isEqualTo(registration.getRegisteredOn().toString());
                assertThat(registrationDto.getStatus()).isEqualTo(registration.getStatus().toString());
            });
        });
    }
}
