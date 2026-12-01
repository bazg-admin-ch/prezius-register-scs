package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RegistrationChangeLogJpaAdapterIT extends ITBase {

    private final RegistrationChangeLogJpaAdapter adapterUnderTest;
    private final RegistrationChangeLogJpaRepository registrationChangeLogJpaRepository;

    @Test
    void store_whenValidChangeLog_thenSavedWithId() {
        // Given
        final LicenceRegistration registration = RegistrationGenerator.generateAsLicence();
        final Registration storedRegistration = storageHelper.store(registration);
        
        final RegistrationChangeLog changeLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.BUSINESS_PARTNER_CHANGE,
                storedRegistration,
                RegistrationChangeTrigger.APPLICATION,
                null
        );

        // When
        final RegistrationChangeLog created = adapterUnderTest.store(changeLog);

        // Then
        final RegistrationChangeLog found = registrationChangeLogJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(found.getId()).isEqualTo(created.getId());
        assertThat(found.getChangeType()).isEqualTo(RegistrationChangeType.BUSINESS_PARTNER_CHANGE);
        assertThat(found.getRegistration().getId()).isEqualTo(storedRegistration.getId());
        assertThat(found.getChangedOn()).isEqualTo(LocalDate.now());
        assertThat(found.getOldBusinessPartnerId()).isNull();
        assertThat(found.getOldBusinessPartnerName()).isNull();
        assertThat(found.getTrigger()).isEqualTo(RegistrationChangeTrigger.APPLICATION);
        assertThat(found.getApplicationId()).isNull();
    }

    @Test
    void getAllByLegacyShabSequenceNumbers_whenCalledWithValidShabSequenceNumbers_thenReturnRegistrationChangeLogs() {
        Stream.of(100L, 200L, 300L, 400L, 500L, 600L, 700L, 800L, 900L)
                .map(sequenceNumber -> RegistrationChangeLogGenerator.generate(rgc -> rgc.legacyShabSequenceNumber(sequenceNumber)))
                .forEach(rgc -> storageHelper.store(rgc));

        final var resultList = adapterUnderTest.getAllByLegacyShabSequenceNumbers(List.of(100L, 600L, 800L));

        assertThat(resultList).hasSize(3);
        assertThat(resultList).extracting(RegistrationChangeLog::getLegacyShabSequenceNumber).containsOnly(100L, 600L, 800L);
    }

    @Test
    void getAllByLegacyInhaberJnCompositeKeys_whenCalledWithValidLegacyInhaberJnCompositeKeys_thenReturnRegistrationChangeLogs() {
        Stream.of("100", "200", "300", "400", "500", "600", "700", "800", "900")
                .map(sequenceNumber -> RegistrationChangeLogGenerator.generate(rgc -> rgc.legacyInhaberJnCompositeKey(sequenceNumber)))
                .forEach(rgc -> storageHelper.store(rgc));

        final var resultList = adapterUnderTest.getAllByLegacyInhaberJnCompositeKeys(List.of("100", "600", "800"));

        assertThat(resultList).hasSize(3);
        assertThat(resultList).extracting(RegistrationChangeLog::getLegacyInhaberJnCompositeKey).containsOnly("100", "600", "800");
    }

    @Test
    void getAllByRegistrationId_whenCalledWithValidId_thenReturnRegistrationChangeLogs() {
        final Registration registration = this.storageHelper.store(RegistrationGenerator.generateAsMark());
        storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc.registration(registration)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc.registration(registration)));

        final var resultList = adapterUnderTest.getAllByRegistrationId(registration.getId());

        assertThat(resultList).hasSize(2);
    }

    @Test
    void existsByRegistrationIdAndChangeType_whenMatchingEntryExists_thenReturnTrue() {
        final Registration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc
                .registration(registration)
                .changeType(RegistrationChangeType.REGISTRATION)));

        final boolean result = adapterUnderTest.existsByRegistrationIdAndChangeType(registration.getId(), RegistrationChangeType.REGISTRATION);

        assertThat(result).isTrue();
    }

    @Test
    void existsByRegistrationIdAndChangeType_whenNoMatchingChangeTypeExists_thenReturnFalse() {
        final Registration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc
                .registration(registration)
                .changeType(RegistrationChangeType.REGISTRATION)));

        final boolean result = adapterUnderTest.existsByRegistrationIdAndChangeType(registration.getId(), RegistrationChangeType.BUSINESS_PARTNER_CHANGE);

        assertThat(result).isFalse();
    }

    @Test
    void existsByRegistrationIdAndChangeType_whenNoEntryForRegistrationExists_thenReturnFalse() {
        final boolean result = adapterUnderTest.existsByRegistrationIdAndChangeType(UUID.randomUUID(), RegistrationChangeType.REGISTRATION);

        assertThat(result).isFalse();
    }

    @Test
    void deleteByRegistrationIdAndChangeTypeAndTrigger_whenMatchingEntriesExist_thenOnlyMatchingEntriesAreDeleted() {
        final Registration registration = storageHelper.store(RegistrationGenerator.generateAsMark());

        final var toDelete = storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc
                .registration(registration)
                .changeType(RegistrationChangeType.DELETION)
                .trigger(RegistrationChangeTrigger.EXPIRATION)));
        final var toKeepDifferentType = storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc
                .registration(registration)
                .changeType(RegistrationChangeType.RENEWAL)
                .trigger(RegistrationChangeTrigger.EXPIRATION)));
        final var toKeepDifferentReason = storageHelper.store(RegistrationChangeLogGenerator.generate(rgc -> rgc
                .registration(registration)
                .changeType(RegistrationChangeType.DELETION)
                .trigger(RegistrationChangeTrigger.APPLICATION)));

        adapterUnderTest.deleteByRegistrationIdAndChangeTypeAndTrigger(
                registration.getId(), RegistrationChangeType.DELETION, RegistrationChangeTrigger.EXPIRATION);

        assertThat(registrationChangeLogJpaRepository.findById(toDelete.getId())).isEmpty();
        assertThat(registrationChangeLogJpaRepository.findById(toKeepDifferentType.getId())).isPresent();
        assertThat(registrationChangeLogJpaRepository.findById(toKeepDifferentReason.getId())).isPresent();
    }

    @Test
    void store_whenStoredWithApplicationId_thenApplicationIdIsPersisted() {
        // Given
        final LicenceRegistration registration = RegistrationGenerator.generateAsLicence();
        final Registration storedRegistration = storageHelper.store(registration);
        final UUID applicationId = UUID.randomUUID();
        final RegistrationChangeLog changeLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.REGISTRATION,
                storedRegistration,
                RegistrationChangeTrigger.APPLICATION,
                applicationId
        );

        // When
        final RegistrationChangeLog created = adapterUnderTest.store(changeLog);

        // Then
        final RegistrationChangeLog found = registrationChangeLogJpaRepository.findById(created.getId()).orElseThrow();
        assertThat(found.getTrigger()).isEqualTo(RegistrationChangeTrigger.APPLICATION);
        assertThat(found.getApplicationId()).isEqualTo(applicationId);
    }
}
