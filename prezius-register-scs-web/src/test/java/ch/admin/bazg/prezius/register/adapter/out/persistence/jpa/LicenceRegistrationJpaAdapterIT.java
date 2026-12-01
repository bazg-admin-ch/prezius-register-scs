package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import kotlin.Pair;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class LicenceRegistrationJpaAdapterIT extends ITBase {

    private final LicenceRegistrationJpaAdapter adapterUnderTest;

    @Test
    void getById_whenCalledWithValidId_thenReturnsLicenceRegistration() {
        final long sequenceNumber1 = 3031L;
        final long sequenceNumberToBeIgnored = 3039L;
        final var storedLicenceRegistration1 = storageHelper.store(
                RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumber1).licenceType(LicenceType.ASSAYER_LICENCE)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumber1).licenceType(LicenceType.PURCHASE_LICENCE)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumberToBeIgnored)));

        final var result = adapterUnderTest.getById(storedLicenceRegistration1.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(storedLicenceRegistration1.getId());
    }

    @Test
    void getAllByShabSequenceNumbers_whenCalledWithValidLegacySequenceNumbers_thenReturnsLicenceRegistrations() {
        final long sequenceNumber1 = 3031L;
        final long sequenceNumber2 = 3032L;
        final long sequenceNumberToBeIgnored = 3039L;
        final var storedLicenceRegistration1 = storageHelper.store(
                RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumber1).licenceType(LicenceType.ASSAYER_LICENCE)));
        final var storedLicenceRegistration2 = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumber1).licenceType(LicenceType.PURCHASE_LICENCE)));
        final var storedLicenceRegistrationToBeIgnored = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumberToBeIgnored)));

        final var resultList = adapterUnderTest.getAllByShabSequenceNumbers(List.of(sequenceNumber1, sequenceNumber2));

        assertThat(resultList)
                .hasSize(2)
                .map(LicenceRegistration::getId)
                .contains(storedLicenceRegistration1.getId(), storedLicenceRegistration2.getId())
                .doesNotContain(storedLicenceRegistrationToBeIgnored.getId());
    }

    @Test
    void getAllByShabSequenceNumbers_whenNoLicenceRegistrationWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(100L)));

        final var resultList = adapterUnderTest.getAllByShabSequenceNumbers(List.of(101L));

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByShabSequenceNumberAndLicenceType_whenCalledWithValidLegacySequenceNumbers_thenReturnsLicenceRegistrations() {
        final long sequenceNumber = 3051L;
        final var licenceType = LicenceType.ASSAYER_LICENCE;
        final var storedLicenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumber).licenceType(licenceType)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(sequenceNumber).licenceType(LicenceType.PURCHASE_LICENCE)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(99L).licenceType(licenceType)));

        final var resultList = adapterUnderTest.getByShabSequenceNumberAndLicenceType(sequenceNumber, licenceType);

        assertThat(resultList)
                .isPresent()
                .map(LicenceRegistration::getId)
                .contains(storedLicenceRegistration.getId());
    }

    @Test
    void getByShabSequenceNumber_whenNoLicenceRegistrationWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.shabSequenceNumber(100L)));

        final var resultList = adapterUnderTest.getByShabSequenceNumberAndLicenceType(101L, LicenceType.MELTERS_LICENCE);

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByLegacyOwnerIdAndLicenceType_whenCalledWithValidLegacyOwnerIdAndLicenceType_thenReturnsLicenceRegistrations() {
        final var legacyOwners = Stream.of(1, 2, 3)
                .map(i -> LegacyOwnerGenerator.generate())
                .peek(lo -> storageHelper.store(lo)).toList();
        Stream.of(  new Pair<>(legacyOwners.getFirst(), LicenceType.ASSAYER_LICENCE),
                    new Pair<>(legacyOwners.get(1), LicenceType.ASSAYER_LICENCE),
                    new Pair<>(legacyOwners.get(1), LicenceType.PURCHASE_LICENCE),
                    new Pair<>(legacyOwners.get(1), LicenceType.MELTERS_LICENCE),
                    new Pair<>(legacyOwners.getLast(), LicenceType.PURCHASE_LICENCE))
            .forEach(pair -> storageHelper.store(
                    RegistrationGenerator.generateAsLicence(r -> r.legacyOwner(pair.getFirst()).licenceType(pair.getSecond()))));

        final var resultList = adapterUnderTest.getByLegacyOwnerIdAndLicenceType(legacyOwners.get(1).getId(), List.of(LicenceType.ASSAYER_LICENCE, LicenceType.MELTERS_LICENCE));

        assertThat(resultList).hasSize(2);
        assertThat(resultList).extracting(lr -> lr.getLegacyOwner().getId()).containsOnly(legacyOwners.get(1).getId());
        assertThat(resultList).extracting(LicenceRegistration::getLicenceType).containsExactly(LicenceType.ASSAYER_LICENCE, LicenceType.MELTERS_LICENCE);
    }
}