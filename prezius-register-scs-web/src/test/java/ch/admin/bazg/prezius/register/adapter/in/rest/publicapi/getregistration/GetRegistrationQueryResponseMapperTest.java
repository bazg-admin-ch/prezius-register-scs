package ch.admin.bazg.prezius.register.adapter.in.rest.publicapi.getregistration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bazg.prezius.register.publicapi.model.GetRegistrationPublicResponseDto;
import ch.admin.bazg.prezius.register.publicapi.model.RegistrationDetailType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GetRegistrationQueryResponseMapperTest {

    private final GetRegistrationQueryResponseMapper mapperUnderTest = Mappers.getMapper(GetRegistrationQueryResponseMapper.class);

    @Test
    void whenBusinessPartnerIsOnboarded_thenMapAllFieldsCorrectly() {
        // given
        final long shabSequenceNumber = 12345L;
        final String businessPartnerId = "a business id";
        final String partnerName = "Test Company";
        final String street = "Test Street";
        final String streetNumber = "123";
        final String zipCode = "3000";
        final String city = "Bern";
        final LocalDate registeredDate = LocalDate.of(2023, 5, 15);
        final LocalDate appliedDate = LocalDate.of(2023, 5, 2);
        final LocalDate expiryDate = LocalDate.of(2028, 7, 1);
        final LocalDate deletionDate = LocalDate.of(2023, 8, 2);
        final LocalDate renewalDate = LocalDate.of(2024, 1, 10);
        final LocalDateTime modificationDate = LocalDateTime.of(2024, 3, 5, 14, 30, 0);
        final RegistrationStatus status = RegistrationStatus.ACTIVE;
        final String imageUrl = "https://example.com/image.png";
        final String registrationUrl = "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020";
        final UUID markImageSourceRegistrationId = UUID.randomUUID();

        final Registration registration = RegistrationGenerator.generateAsMark(
                b -> b
                        .markType(MarkType.ASSAYERS_MARK)
                        .shabSequenceNumber(shabSequenceNumber)
                        .registeredOn(registeredDate)
                        .appliedOn(appliedDate)
                        .deletedOn(deletionDate)
                        .lastRenewalOn(renewalDate)
                        .modifiedAt(modificationDate)
                        .expiresOn(expiryDate)
                        .markImageSourceRegistrationId(markImageSourceRegistrationId));
        final BusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate(
                b -> b
                        .id(businessPartnerId)
                        .companyName(partnerName)
                        .addressStreet(street)
                        .addressNumber(streetNumber)
                        .addressZipCode(zipCode)
                        .addressCity(city));

        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                businessPartner,
                status,
                imageUrl,
                registrationUrl);

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(registration.getId());
        assertThat(result.getDetailType()).isEqualTo(RegistrationDetailType.ASSAYERS_MARK);
        assertThat(result.getBusinessId()).isEqualTo(registration.getBusinessId());
        assertThat(result.getDocumentIdEn()).isEqualTo(registration.getPdfDocumentId().getEn());
        assertThat(result.getDocumentIdDe()).isEqualTo(registration.getPdfDocumentId().getDe());
        assertThat(result.getDocumentIdFr()).isEqualTo(registration.getPdfDocumentId().getFr());
        assertThat(result.getDocumentIdIt()).isEqualTo(registration.getPdfDocumentId().getIt());
        assertThat(result.getBusinessPartnerId()).isEqualTo(businessPartnerId);
        assertThat(result.getBusinessPartnerName()).isEqualTo(partnerName);
        assertThat(result.getBusinessPartnerStreet()).isEqualTo("Test Street 123");
        assertThat(result.getBusinessPartnerZipCode()).isEqualTo(zipCode);
        assertThat(result.getBusinessPartnerCity()).isEqualTo(city);
        assertThat(result.getRegisteredOn()).isEqualTo(registeredDate);
        assertThat(result.getAppliedOn()).isEqualTo(appliedDate);
        assertThat(result.getExpiresOn()).isEqualTo(expiryDate);
        assertThat(result.getStatus()).isEqualTo(GetRegistrationPublicResponseDto.StatusEnum.ACTIVE);
        assertThat(result.getRegistrationImageUrl()).isEqualTo(imageUrl);
        assertThat(result.getRegistrationUrl()).isEqualTo(registrationUrl);
        assertThat(result.getMarkImageSourceRegistrationId()).isEqualTo(markImageSourceRegistrationId);
        assertThat(result.getLastRenewalOn()).isEqualTo(renewalDate);
        assertThat(result.getDeletedOn()).isEqualTo(deletionDate);
        assertThat(result.getModifiedAt()).isEqualTo(modificationDate);
    }

    @Test
    void whenBusinessPartnerIsLegacyOwner_thenBusinessPartnerIdShouldBeNull() {
        // given
        final String partnerName = "Test Company";
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.licenceType(LicenceType.MELTERS_LICENCE));
        final BusinessPartner businessPartner = LegacyOwnerGenerator.generate(lo -> lo.name(partnerName));

        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                businessPartner,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(registration.getId());
        assertThat(result.getDetailType()).isEqualTo(RegistrationDetailType.MELTERS_LICENCE);
        assertThat(result.getBusinessPartnerId()).isNull();
        assertThat(result.getBusinessPartnerName()).isEqualTo(partnerName);
    }

    @Test
    void whenBusinessPartnerIsNull_thenBusinessPartnerIdShouldBeNull() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence();
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(registration.getId());
        assertThat(result.getBusinessPartnerId()).isNull();
        assertThat(result.getBusinessPartnerName()).isNull();
    }

    @Test
    void whenExpiresOnIsNull_thenNullIsReturned() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.expiresOn(null));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getExpiresOn()).isNull();
    }

    @Test
    void whenExpiresOnIsSet_thenSetValueIsReturned() {
        // given
        final LocalDate expiryDate = LocalDate.of(2030, 6, 15);
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.expiresOn(expiryDate));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getExpiresOn()).isEqualTo(expiryDate);
    }

    @Test
    void whenLastRenewalOnIsNull_thenNullIsReturned() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.lastRenewalOn(null));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getLastRenewalOn()).isNull();
    }

    @Test
    void whenLastRenewalOnIsSet_thenSetValueIsReturned() {
        // given
        final LocalDate renewalDate = LocalDate.of(2024, 2, 20);
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.lastRenewalOn(renewalDate));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getLastRenewalOn()).isEqualTo(renewalDate);
    }

    @Test
    void whenDeletedOnIsNull_thenNullIsReturned() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.deletedOn(null));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getDeletedOn()).isNull();
    }

    @Test
    void whenDeletedOnIsSet_thenSetValueIsReturned() {
        // given
        final LocalDate deletedOn = LocalDate.of(2023, 11, 15);
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.deletedOn(deletedOn));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getDeletedOn()).isEqualTo(deletedOn);
    }

    @Test
    void whenModifiedAtIsNull_thenNullIsReturned() {
        // given
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.modifiedAt(null));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getModifiedAt()).isNull();
    }

    @Test
    void whenModifiedAtIsSet_thenSetValueIsReturned() {
        // given
        final LocalDateTime modifiedAt = LocalDateTime.of(2024, 5, 10, 9, 0, 0);
        final Registration registration = RegistrationGenerator.generateAsLicence(b -> b.modifiedAt(modifiedAt));
        final GetRegistrationQuery.Output output = new GetRegistrationQuery.Output(
                registration,
                null,
                RegistrationStatus.ACTIVE,
                "https://example.com/image.png",
                "https://metallo-prezioso.ch/views/mark-registrations/59c50b5a-abec-4282-a1d4-37b4b55a4020");

        // when
        final GetRegistrationPublicResponseDto result = mapperUnderTest.toResponseDto(output);

        // then
        assertThat(result.getModifiedAt()).isEqualTo(modifiedAt);
    }
}
