package ch.admin.bazg.prezius.register.application.implementation.processbusinesspartneruidexpiration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessBusinessPartnerUidExpirationUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ProcessBusinessPartnerUidExpirationHandlerIT extends ITBase {

    private final ProcessBusinessPartnerUidExpirationUseCase handlerUnderTest;

    @MockitoBean
    private final GetRegistrationApplicationPort getRegistrationApplicationPort;
    @MockitoBean
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;
    @MockitoBean
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;

    @Test
    void whenBusinessPartnerUidValidUntilIsInThePast_thenRegistrationIsDeactivatedAndNotificationSent() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b ->
                b.id("BP_TEST_001").uid("CHE-123.456.789").uidValidUntil(LocalDate.now().minusDays(1))));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsLicence(b ->
                b.licenceType(LicenceType.PURCHASE_REGISTRATION).businessPartner(bp)));

        handlerUnderTest.process();

        final var deactivatedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(deactivatedRegistration.getDeletedOn()).isNotNull();

        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(registration.getId());
        assertThat(changeLogs).hasSize(1);
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.DELETION);
        assertThat(changeLogs.getFirst().getTrigger()).isEqualTo(RegistrationChangeTrigger.BP_UID_EXPIRATION);

        verify(sendNotificationPort).sendRegistrationDeletedNotification(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeTrigger.BP_UID_EXPIRATION));
    }

    @Test
    void whenBusinessPartnerUidIsMissing_thenRegistrationIsDeactivatedAndNotificationSent() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b ->
                b.id("BP_TEST_002").uid(null).uidValidUntil(null)));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsLicence(b ->
                b.licenceType(LicenceType.PURCHASE_REGISTRATION).businessPartner(bp)));

        handlerUnderTest.process();

        final var deactivatedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(deactivatedRegistration.getDeletedOn()).isNotNull();

        verify(sendNotificationPort).sendRegistrationDeletedNotification(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeTrigger.BP_UID_EXPIRATION));
    }

    @Test
    void whenBusinessPartnerUidIsValid_thenNoActionIsTaken() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b ->
                b.id("BP_TEST_003").uid("CHE-123.456.789").uidValidUntil(LocalDate.now().plusYears(1))));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsLicence(b ->
                b.licenceType(LicenceType.PURCHASE_REGISTRATION).businessPartner(bp)));

        handlerUnderTest.process();

        final var untouchedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(untouchedRegistration.getDeletedOn()).isNull();

        verify(sendNotificationPort, never()).sendRegistrationDeletedNotification(any(), any());
    }

    @Test
    void whenRegistrationHasNoBusinessPartner_thenNoActionIsTaken() {
        final var registration = storageHelper.store(RegistrationGenerator.generateAsLicence(b ->
                b.licenceType(LicenceType.PURCHASE_REGISTRATION).businessPartner(null)));

        handlerUnderTest.process();

        final var untouchedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(untouchedRegistration.getDeletedOn()).isNull();

        verify(sendNotificationPort, never()).sendRegistrationDeletedNotification(any(), any());
    }

    @Test
    void whenRegistrationIsNotAPurchaseRegistration_thenNoActionIsTaken() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b ->
                b.id("BP_TEST_004").uid(null).uidValidUntil(null)));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsLicence(b ->
                b.licenceType(LicenceType.MELTERS_LICENCE).businessPartner(bp)));

        handlerUnderTest.process();

        final var untouchedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(untouchedRegistration.getDeletedOn()).isNull();

        verify(sendNotificationPort, never()).sendRegistrationDeletedNotification(any(), any());
    }

    @Nested
    class WhenFeatureFlagPrezius3_0Disabled {

        @Test
        void thenRegistrationRemainsActiveAndNoNotificationIsSent() {
            FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);

            try {
                final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b ->
                        b.id("BP_TEST_005").uid(null).uidValidUntil(null)));
                final var registration = storageHelper.store(RegistrationGenerator.generateAsLicence(b ->
                        b.licenceType(LicenceType.PURCHASE_REGISTRATION).businessPartner(bp)));

                handlerUnderTest.process();

                final var untouchedRegistration = registrationJpaRepository.findById(registration.getId()).orElseThrow();
                assertThat(untouchedRegistration.getDeletedOn()).isNull();

                assertThat(registrationChangeLogJpaRepository.getByRegistrationId(registration.getId())).isEmpty();

                verify(sendNotificationPort, never()).sendRegistrationDeletedNotification(any(), any());
            } finally {
                FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
            }
        }
    }
}
