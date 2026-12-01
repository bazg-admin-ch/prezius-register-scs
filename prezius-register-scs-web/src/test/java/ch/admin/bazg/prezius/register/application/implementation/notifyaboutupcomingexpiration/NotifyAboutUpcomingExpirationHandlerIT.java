package ch.admin.bazg.prezius.register.application.implementation.notifyaboutupcomingexpiration;

import ch.admin.bazg.prezius.register.adapter.out.persistence.jpa.RegistrationJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class NotifyAboutUpcomingExpirationHandlerIT extends ITBase {

    private final NotifyAboutUpcomingExpirationHandler handlerUnderTest;

    private final RegistrationJpaRepository registrationJpaRepository;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;

    @Test
    void whenExpiringRegistrationsExist_thenSendsNotificationAndSetsTimestamp() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().plusDays(30)).businessPartner(bp)));

        handlerUnderTest.process();

        verify(sendNotificationPort).sendExpirationWarningNotification(any());
        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        assertThat(registrations.getFirst().getExpirationWarningSentAt()).isNotNull();
    }

    @Test
    void whenNoExpiringRegistrations_thenNoNotificationsSent() {
        handlerUnderTest.process();

        verify(sendNotificationPort, never()).sendExpirationWarningNotification(any());
    }

    @Test
    void whenRegistrationHasNoBusinessPartner_thenSkipsNotification() {
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().plusDays(30)).businessPartner(null)));

        handlerUnderTest.process();

        verify(sendNotificationPort, never()).sendExpirationWarningNotification(any());
    }

    @Test
    void whenRegistrationAlreadyNotified_thenSkipsNotification() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_002")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().plusDays(30))
                        .businessPartner(bp)
                        .expirationWarningSentAt(java.time.LocalDateTime.now().minusDays(1))));

        handlerUnderTest.process();

        verify(sendNotificationPort, never()).sendExpirationWarningNotification(any());
    }

    @Test
    void whenRegistrationExpiresOutsideWarningWindow_thenSkipsNotification() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_003")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().plusDays(91)).businessPartner(bp)));

        handlerUnderTest.process();

        verify(sendNotificationPort, never()).sendExpirationWarningNotification(any());
    }

    @Test
    void whenRegistrationExpiresExactlyAtWarningDeadline_thenSendsNotification() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_005")));
        storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(LocalDate.now().plusDays(90)).businessPartner(bp)));

        handlerUnderTest.process();

        verify(sendNotificationPort).sendExpirationWarningNotification(any());
        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        assertThat(registrations.getFirst().getExpirationWarningSentAt()).isNotNull();
    }

    @Nested
    class WhenFeatureFlagPrezius3_0Disabled {

        @Test
        void thenDoesNotQueryOrSendNotifications() {
            FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);

            try {
                final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_004")));
                storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                        b.expiresOn(LocalDate.now().plusDays(30)).businessPartner(bp)));

                handlerUnderTest.process();

                verify(sendNotificationPort, never()).sendExpirationWarningNotification(any());
            } finally {
                FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
            }
        }
    }
}
