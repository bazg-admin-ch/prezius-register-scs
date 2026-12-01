package ch.admin.bazg.prezius.register.application.ports.out.message;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;

public interface SendNotificationPort {
    void sendMarksAuthorizationsTransferredNotification(String businessPartnerId);
    void sendRegistrationCreatedNotification(Registration registration);

    void sendExpirationWarningNotification(Registration registration);

    void sendExpirationNoticeNotification(Registration registration);

    void sendRegistrationRenewedNotification(Registration registration);

    void sendRegistrationDeletedNotification(Registration registration, RegistrationChangeTrigger trigger);
}
