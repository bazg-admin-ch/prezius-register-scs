package ch.admin.bazg.prezius.register.application.implementation.processexpiredregistrations;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessExpiredRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetExpiringRegistrationsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
class ProcessExpiredRegistrationsHandler implements ProcessExpiredRegistrationsUseCase {

    private final GetExpiringRegistrationsPort getExpiringRegistrationsPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final StoreRegistrationChangeLogPort storeRegistrationChangeLogPort;
    private final SendNotificationPort sendNotificationPort;

    @Override
    @Transactional
    public void process() {
        final var today = LocalDate.now();
        final var now = LocalDateTime.now();

        final var expiredRegistrations = getExpiringRegistrationsPort.findExpiredNotYetDeactivated(today);
        log.info("Found {} expired registrations to process", expiredRegistrations.size());

        expiredRegistrations.forEach(registration -> {
            registration.deactivate();

            final var changeLog = RegistrationChangeLog.createNew(
                    RegistrationChangeType.DELETION,
                    registration,
                    RegistrationChangeTrigger.EXPIRATION,
                    null
            );
            storeRegistrationChangeLogPort.store(changeLog);

            if (FeatureFlags.PREZIUS_3_0.isActive()
                    && registration.getBusinessPartner() != null) {
                sendNotificationPort.sendExpirationNoticeNotification(registration);
                registration.markExpirationNoticeSent(now);
            }

            storeRegistrationPort.store(registration);
            log.info("Processed expired registration {}", registration.getBusinessId());
        });
    }
}
