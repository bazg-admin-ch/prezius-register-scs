package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationChangeLogTest {

    @Test
    void createFromShabLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final long legacyShabSequenceNumber = 12345L;
        final RegistrationChangeType changeType = RegistrationChangeType.BUSINESS_PARTNER_CHANGE;
        final Registration registration = LicenceRegistration.builder().build();
        final LocalDate changedOn = LocalDate.of(2023, 5, 15);
        final UUID oldLegacyOwnerId = UUID.randomUUID();

        // When
        final RegistrationChangeLog result = RegistrationChangeLog.createFromShabLegacyData(
                legacyShabSequenceNumber, changeType, registration, changedOn, oldLegacyOwnerId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getChangeType()).isEqualTo(changeType);
        assertThat(result.getRegistration()).isEqualTo(registration);
        assertThat(result.getLegacyShabSequenceNumber()).isEqualTo(legacyShabSequenceNumber);
        assertThat(result.getChangedOn()).isEqualTo(changedOn);
        assertThat(result.getOldLegacyOwnerId()).isEqualTo(oldLegacyOwnerId);
        assertThat(result.getOldBusinessPartnerId()).isNull();
        assertThat(result.getOldBusinessPartnerName()).isNull();
        assertThat(result.getTrigger()).isEqualTo(RegistrationChangeTrigger.LEGACY_DATA_SYNCHRONIZATION);
        assertThat(result.getApplicationId()).isNull();
    }

    @Test
    void createFromInhaberJnLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final String compositeKey = "key";
        final RegistrationChangeType changeType = RegistrationChangeType.BUSINESS_PARTNER_CHANGE;
        final Registration registration = LicenceRegistration.builder().build();
        final LocalDate changedOn = LocalDate.of(2023, 5, 15);
        final UUID oldLegacyOwnerId = UUID.randomUUID();

        // When
        final RegistrationChangeLog result = RegistrationChangeLog.createFromInhaberJnLegacyData(
                compositeKey, changeType, registration, changedOn, oldLegacyOwnerId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getChangeType()).isEqualTo(changeType);
        assertThat(result.getRegistration()).isEqualTo(registration);
        assertThat(result.getLegacyInhaberJnCompositeKey()).isEqualTo(compositeKey);
        assertThat(result.getChangedOn()).isEqualTo(changedOn);
        assertThat(result.getOldLegacyOwnerId()).isEqualTo(oldLegacyOwnerId);
        assertThat(result.getOldBusinessPartnerId()).isNull();
        assertThat(result.getOldBusinessPartnerName()).isNull();
        assertThat(result.getTrigger()).isEqualTo(RegistrationChangeTrigger.LEGACY_DATA_SYNCHRONIZATION);
        assertThat(result.getApplicationId()).isNull();
    }

    @Test
    void createNew_whenCalledWithTriggerAndApplicationId_thenAllFieldsAreSet() {
        // Given
        final RegistrationChangeType changeType = RegistrationChangeType.TRANSFER_OF_MARK;
        final Registration registration = LicenceRegistration.builder().build();
        final RegistrationChangeTrigger trigger = RegistrationChangeTrigger.APPLICATION;
        final UUID applicationId = UUID.randomUUID();

        // When
        final RegistrationChangeLog result = RegistrationChangeLog.createNew(changeType, registration, trigger, applicationId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getChangeType()).isEqualTo(changeType);
        assertThat(result.getRegistration()).isEqualTo(registration);
        assertThat(result.getLegacyShabSequenceNumber()).isNull();
        assertThat(result.getChangedOn()).isEqualTo(LocalDate.now());
        assertThat(result.getOldLegacyOwnerId()).isNull();
        assertThat(result.getOldBusinessPartnerId()).isNull();
        assertThat(result.getOldBusinessPartnerName()).isNull();
        assertThat(result.getTrigger()).isEqualTo(trigger);
        assertThat(result.getApplicationId()).isEqualTo(applicationId);
    }

    @Test
    void createNew_whenCalledWithNullApplicationId_thenApplicationIdIsNull() {
        // Given
        final RegistrationChangeType changeType = RegistrationChangeType.DELETION;
        final Registration registration = LicenceRegistration.builder().build();
        final RegistrationChangeTrigger trigger = RegistrationChangeTrigger.EXPIRATION;

        // When
        final RegistrationChangeLog result = RegistrationChangeLog.createNew(changeType, registration, trigger, null);

        // Then
        assertThat(result.getTrigger()).isEqualTo(RegistrationChangeTrigger.EXPIRATION);
        assertThat(result.getApplicationId()).isNull();
    }
}
