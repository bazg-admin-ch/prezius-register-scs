package ch.admin.bazg.prezius.register.application.implementation.notifyaboutupcomingexpiration;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.NotifyAboutUpcomingExpirationUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetExpiringRegistrationsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
class NotifyAboutUpcomingExpirationHandler implements NotifyAboutUpcomingExpirationUseCase {

    private final NotifyAboutUpcomingExpirationProperties properties;
    private final GetExpiringRegistrationsPort getExpiringRegistrationsPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final SendNotificationPort sendNotificationPort;

    @Override
    @Transactional
    public void process() {
        if (!FeatureFlags.PREZIUS_3_0.isActive()) {
            log.info("Feature flag PREZIUS_3_0 is disabled, skipping expiration warning notifications.");
            return;
        }

        final var today = LocalDate.now();
        final var now = LocalDateTime.now();
        final var expirationDeadline = today.plusDays(properties.getExpirationWarningDays());

        final var expiringRegistrations = getExpiringRegistrationsPort.findActiveExpiringBefore(expirationDeadline);
        log.info("Found {} registrations expiring before {}", expiringRegistrations.size(), expirationDeadline);

        expiringRegistrations.forEach(registration -> {
            if (registration.getBusinessPartner() == null) {
                log.warn("Registration {} has no business partner, skipping expiration warning notification.", registration.getBusinessId());
                return;
            }
            sendNotificationPort.sendExpirationWarningNotification(registration);
            registration.markExpirationWarningSent(now);
            storeRegistrationPort.store(registration);
            log.info("Sent expiration warning for registration {}", registration.getBusinessId());
        });
    }
}
