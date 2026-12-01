package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.legacyowner;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeLegacyOwnerStepIT extends ITBase {

    @Autowired
    private SynchronizeLegacyOwnerStep stepUnderTest;

    @Test
    void fetchLegacyEntities_shouldReturnInhaberList() {
        // Given
        final var seqNr1 = 5L;
        final var seqNr2 = 10L;
        storageHelper.store(inhaberGenerator.generate(b -> b.seqNr(seqNr1)));
        storageHelper.store(inhaberGenerator.generate(b -> b.seqNr(seqNr2)));

        // When
        final List<Inhaber> result = stepUnderTest.fetchLegacyEntities(List.of(seqNr1, seqNr2));

        // Then
        assertThat(result)
                .hasSize(2)
                .map(Inhaber::getSeqNr)
                .contains(seqNr1, seqNr2);
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedLegacyOwners() {
        // Given
        final long sequenceNumber1 = 45L;
        final long sequenceNumber2 = 78L;
        final long sequenceNumberNoLegacyOwner = 123L;
        final var legacyOwner1 = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber1)));
        final var legacyOwner2 = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber2)));

        // When
        final Map<Long, LegacyOwner> result = stepUnderTest.fetchPreziusEntitiesMap(List.of(sequenceNumber1, sequenceNumber2, sequenceNumberNoLegacyOwner));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(sequenceNumber1).getId()).isEqualTo(legacyOwner1.getId());
        assertThat(result.get(sequenceNumber2).getId()).isEqualTo(legacyOwner2.getId());
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewLegacyOwner() {
        // Given
        final long sequenceNumber = 4786L;
        final String name = "Test Owner";
        final String addressStreet1 = "Test Street 1";
        final String addressStreet2 = "Test Street 2";
        final String addressStreet3 = "Test Street 3";
        final String addressZipCode = "12345";
        final String addressCity = "Test City";
        final String addressCountry = "Test Country";
        final String phoneNumber1 = "123456789";
        final String phoneNumber2 = "987654321";
        final String phoneNumberInternational = "+417987654321";
        final String email = "<EMAIL>";
        final String correspondenceLanguage = "de";
        final String contactPerson = "Test Contact Person";
        final String businessType = "Test Business Type";
        final String remark = "Test Remark";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var inhaber = inhaberGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .name(name)
                        .adress1(addressStreet1)
                        .adress2(addressStreet2)
                        .adress3(addressStreet3)
                        .plzPlz(addressZipCode)
                        .plzOrt(addressCity)
                        .land(addressCountry)
                        .telefon1(phoneNumber1)
                        .telefon2(phoneNumber2)
                        .intTel(phoneNumberInternational)
                        .eMail(email)
                        .spc(correspondenceLanguage)
                        .konPerson(contactPerson)
                        .geschart(businessType)
                        .bemerkung(remark)
                        .dc(createdAt)
                        .dm(modifiedAt));

        // When
        stepUnderTest.createNewPreziusEntity(inhaber);

        // Then
        final var foundLegacyOwner = legacyOwnerJpaRepository.getByLegacySequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundLegacyOwner.getLegacySequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundLegacyOwner.getMatchedBusinessPartner()).isNull();
        assertThat(foundLegacyOwner.getName()).isEqualTo(name);
        assertThat(foundLegacyOwner.getAddressStreet1()).isEqualTo(addressStreet1);
        assertThat(foundLegacyOwner.getAddressStreet2()).isEqualTo(addressStreet2);
        assertThat(foundLegacyOwner.getAddressStreet3()).isEqualTo(addressStreet3);
        assertThat(foundLegacyOwner.getAddressZipCode()).isEqualTo(addressZipCode);
        assertThat(foundLegacyOwner.getAddressCity()).isEqualTo(addressCity);
        assertThat(foundLegacyOwner.getAddressCountry()).isEqualTo(addressCountry);
        assertThat(foundLegacyOwner.getPhoneNumber1()).isEqualTo(phoneNumber1);
        assertThat(foundLegacyOwner.getPhoneNumber2()).isEqualTo(phoneNumber2);
        assertThat(foundLegacyOwner.getPhoneNumberInternational()).isEqualTo(phoneNumberInternational);
        assertThat(foundLegacyOwner.getEmail()).isEqualTo(email);
        assertThat(foundLegacyOwner.getCorrespondenceLanguage()).isEqualTo(correspondenceLanguage);
        assertThat(foundLegacyOwner.getContactPerson()).isEqualTo(contactPerson);
        assertThat(foundLegacyOwner.getBusinessType()).isEqualTo(businessType);
        assertThat(foundLegacyOwner.getRemark()).isEqualTo(remark);
        assertThat(foundLegacyOwner.getCreatedAt()).isEqualTo(LocalDateTime.of(createdAt, LocalTime.of(0, 0, 0)));
        assertThat(foundLegacyOwner.getModifiedAt()).isEqualTo(LocalDateTime.of(modifiedAt, LocalTime.of(0, 0, 0)));
    }

    @Test
    void updatePreziusEntity_shouldUpdateExistingLegacyOwner() {
        final long sequenceNumber = 4786L;
        final String name = "Updated Test Owner";
        final String addressStreet1 = "Updated Test Street 1";
        final String addressStreet2 = "Updated Test Street 2";
        final String addressStreet3 = "Updated Test Street 3";
        final String addressZipCode = "Updated 12345";
        final String addressCity = "Updated Test City";
        final String addressCountry = "Updated Test Country";
        final String phoneNumber1 = "Updated 123456789";
        final String phoneNumber2 = "Updated 987654321";
        final String phoneNumberInternational = "Updated +417987654321";
        final String email = "Updated EMAIL";
        final String correspondenceLanguage = "Updated de";
        final String contactPerson = "Updated Test Contact Person";
        final String businessType = "Updated Test Business Type";
        final String remark = "Updated Test Remark";
        final LocalDate modifiedAt = LocalDate.of(2025, 5, 30);
        final var inhaber = inhaberGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .name(name)
                        .adress1(addressStreet1)
                        .adress2(addressStreet2)
                        .adress3(addressStreet3)
                        .plzPlz(addressZipCode)
                        .plzOrt(addressCity)
                        .land(addressCountry)
                        .telefon1(phoneNumber1)
                        .telefon2(phoneNumber2)
                        .intTel(phoneNumberInternational)
                        .eMail(email)
                        .spc(correspondenceLanguage)
                        .konPerson(contactPerson)
                        .geschart(businessType)
                        .bemerkung(remark)
                        .dm(modifiedAt));
        final var existingLegacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber)));

        // When
        stepUnderTest.updatePreziusEntity(inhaber, existingLegacyOwner);

        // Then
        final var foundLegacyOwner = legacyOwnerJpaRepository.findById(existingLegacyOwner.getId()).orElseThrow();
        assertThat(foundLegacyOwner.getLegacySequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundLegacyOwner.getMatchedBusinessPartner()).isNull();
        assertThat(foundLegacyOwner.getName()).isEqualTo(name);
        assertThat(foundLegacyOwner.getAddressStreet1()).isEqualTo(addressStreet1);
        assertThat(foundLegacyOwner.getAddressStreet2()).isEqualTo(addressStreet2);
        assertThat(foundLegacyOwner.getAddressStreet3()).isEqualTo(addressStreet3);
        assertThat(foundLegacyOwner.getAddressZipCode()).isEqualTo(addressZipCode);
        assertThat(foundLegacyOwner.getAddressCity()).isEqualTo(addressCity);
        assertThat(foundLegacyOwner.getAddressCountry()).isEqualTo(addressCountry);
        assertThat(foundLegacyOwner.getPhoneNumber1()).isEqualTo(phoneNumber1);
        assertThat(foundLegacyOwner.getPhoneNumber2()).isEqualTo(phoneNumber2);
        assertThat(foundLegacyOwner.getPhoneNumberInternational()).isEqualTo(phoneNumberInternational);
        assertThat(foundLegacyOwner.getEmail()).isEqualTo(email);
        assertThat(foundLegacyOwner.getCorrespondenceLanguage()).isEqualTo(correspondenceLanguage);
        assertThat(foundLegacyOwner.getContactPerson()).isEqualTo(contactPerson);
        assertThat(foundLegacyOwner.getBusinessType()).isEqualTo(businessType);
        assertThat(foundLegacyOwner.getRemark()).isEqualTo(remark);
        assertThat(foundLegacyOwner.getCreatedAt()).isEqualTo(existingLegacyOwner.getCreatedAt());
        assertThat(foundLegacyOwner.getModifiedAt()).isEqualTo(LocalDateTime.of(modifiedAt, LocalTime.of(0, 0, 0)));
    }

}
