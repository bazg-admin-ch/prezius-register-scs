package ch.admin.bazg.prezius.register.adapter.out.mock.notification;

import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Profile("notification-mock")
@Service
@NoArgsConstructor
@Slf4j
class NotificationMockAdapter implements SendNotificationPort {

    @Override
    public void sendMarksAuthorizationsTransferredNotification(final String businessPartnerId) {
        log.info("Sending marks and authorizations transferred notification for BP {}", businessPartnerId);
    }

    @Override
    public void sendRegistrationCreatedNotification(final Registration registration) {
        log.info("Sending registration created notification for BP {}", registration.getBusinessPartner().getId());
    }

    @Override
    public void sendExpirationWarningNotification(final Registration registration) {
        log.info("Sending expiration warning notification for registration {}", registration.getBusinessId());
    }

    @Override
    public void sendExpirationNoticeNotification(final Registration registration) {
        log.info("Sending expiration notice notification for registration {}", registration.getBusinessId());
    }

    @Override
    public void sendRegistrationRenewedNotification(final Registration registration) {
        log.info("Sending registration renewed notification for registration {}", registration.getBusinessId());
    }

    @Override
    public void sendRegistrationDeletedNotification(final Registration registration, final RegistrationChangeTrigger trigger) {
        log.info("Sending registration deleted notification for registration {} (trigger {})", registration.getBusinessId(), trigger);
    }
}
