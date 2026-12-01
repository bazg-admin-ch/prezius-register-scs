package ch.admin.bazg.prezius.register.application.implementation.processexpiredregistrations;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationChangeLogJpaRepository;
import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationJpaRepository;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class ProcessExpiredRegistrationsHandlerIT extends ITBase {

    private final ProcessExpiredRegistrationsHandler handlerUnderTest;

    private final RegistrationJpaRepository registrationJpaRepository;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;

    @ParameterizedTest
    @CsvSource({"-1, true", "0, true", "1, false"})
    void givenCollectiveMarkAtExpiryBoundary_whenProcessTwice_thenOnlyDueMarkIsDeactivatedOnce(final int daysUntilExpiry, final boolean expired) {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .markType(MarkType.COLLECTIVE_RESPONSIBILITY_MARK)
                .expiresOn(LocalDate.now().plusDays(daysUntilExpiry))
                .businessPartner(bp)));

        handlerUnderTest.process();
        handlerUnderTest.process();

        final var processed = registrationJpaRepository.findById(registration.getId()).orElseThrow();
        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(registration.getId());
        if (expired) {
            assertThat(processed.getDeletedOn()).isEqualTo(LocalDate.now());
            assertThat(processed.isActive()).isFalse();
            assertThat(processed.getExpirationNoticeSentAt()).isNotNull();
            assertThat(changeLogs).singleElement().satisfies(log -> {
                assertThat(log.getChangeType()).isEqualTo(RegistrationChangeType.DELETION);
                assertThat(log.getTrigger()).isEqualTo(RegistrationChangeTrigger.EXPIRATION);
                assertThat(log.getApplicationId()).isNull();
            });
            verify(sendNotificationPort).sendExpirationNoticeNotification(any());
        } else {
            assertThat(processed.getDeletedOn()).isNull();
            assertThat(processed.isActive()).isTrue();
            assertThat(changeLogs).isEmpty();
            verify(sendNotificationPort, never()).sendExpirationNoticeNotification(any());
        }
    }

    @Test
    void whenExpiredRegistrationsExist_thenDeactivatesAndCreatesChangeLogAndSendsNotification() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().minusDays(1)).businessPartner(bp)));

        handlerUnderTest.process();

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        assertThat(registrations.getFirst().getDeletedOn()).isNotNull();
        assertThat(registrations.getFirst().getExpirationNoticeSentAt()).isNotNull();

        final var changeLogs = registrationChangeLogJpaRepository.findAll();
        assertThat(changeLogs).hasSize(1);
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.DELETION);
        assertThat(changeLogs.getFirst().getTrigger()).isEqualTo(RegistrationChangeTrigger.EXPIRATION);
        assertThat(changeLogs.getFirst().getApplicationId()).isNull();

        verify(sendNotificationPort).sendExpirationNoticeNotification(any());
    }

    @Test
    void whenNoExpiredRegistrations_thenNothingHappens() {
        handlerUnderTest.process();

        verify(sendNotificationPort, never()).sendExpirationNoticeNotification(any());
        assertThat(registrationChangeLogJpaRepository.findAll()).isEmpty();
    }

    @Test
    void whenRegistrationExpiresOnToday_thenDeactivates() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_005")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now()).businessPartner(bp)));

        handlerUnderTest.process();

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        assertThat(registrations.getFirst().getDeletedOn()).isNotNull();
        verify(sendNotificationPort).sendExpirationNoticeNotification(any());
    }

    @Test
    void whenExpiredRegistrationHasNoBusinessPartner_thenDeactivatesButSkipsNotification() {
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().minusDays(1)).businessPartner(null)));

        handlerUnderTest.process();

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        assertThat(registrations.getFirst().getDeletedOn()).isNotNull();

        final var changeLogs = registrationChangeLogJpaRepository.findAll();
        assertThat(changeLogs).hasSize(1);

        verify(sendNotificationPort, never()).sendExpirationNoticeNotification(any());
        assertThat(registrations.getFirst().getExpirationNoticeSentAt()).isNull();
    }

    @Test
    void whenRegistrationAlreadyNotified_thenSkipsProcessing() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_002")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().minusDays(1))
                        .businessPartner(bp)
                        .expirationNoticeSentAt(java.time.LocalDateTime.now().minusDays(1))));

        handlerUnderTest.process();

        verify(sendNotificationPort, never()).sendExpirationNoticeNotification(any());
        assertThat(registrationChangeLogJpaRepository.findAll()).isEmpty();
    }

    @Nested
    class WhenFeatureFlagPrezius3_0Disabled {

        @Test
        void thenDeactivatesRegistrationButDoesNotSendNotification() {
            FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);

            try {
                final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_003")));
                storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                        b.expiresOn(LocalDate.now().minusDays(1)).businessPartner(bp)));

                handlerUnderTest.process();

                final var registrations = registrationJpaRepository.findAll();
                assertThat(registrations).hasSize(1);
                assertThat(registrations.getFirst().getDeletedOn()).isNotNull();

                final var changeLogs = registrationChangeLogJpaRepository.findAll();
                assertThat(changeLogs).hasSize(1);

                verify(sendNotificationPort, never()).sendExpirationNoticeNotification(any());
                assertThat(registrations.getFirst().getExpirationNoticeSentAt()).isNull();
            } finally {
                FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
            }
        }
    }
}
