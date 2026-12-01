package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;

@Component
@Profile("!notification-mock")
@RequiredArgsConstructor
@Slf4j
class NotificationKafkaAdapter implements SendNotificationPort {

    private static final String LOG_MESSAGE = "Sent %s: {}.".formatted(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final TransactionalOutbox outbox;
    private final NotificationProperties notificationProperties;
    private final NotificationMessages notificationMessages;
    private final NotificationAttachments notificationAttachments;

    @Override
    public void sendMarksAuthorizationsTransferredNotification(final String businessPartnerId) {
        final var notificationLink = notificationProperties.registerApplicationUrl();
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(businessPartnerId)
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(notificationMessages.getMarksAuthorizationsTransferredMessages())
                .attachments(notificationAttachments.getMarksAuthorizationsTransferredAttachments(notificationLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, businessPartnerId);
    }

    @Override
    public void sendRegistrationCreatedNotification(final Registration registration) {
        final String registrationDetailViewLink = generateRegistrationDetailViewLink(registration);
        final var notificationLink = notificationProperties.registerApplicationUrl();
        final var messages = registration.getDetailType() == LicenceType.INDIVIDUAL_MELTERS_LICENCE
                ? notificationMessages.getIndividualMeltersLicenceCreatedMessages(registrationDetailViewLink)
                : notificationMessages.getRegistrationCreatedMessages(registration.getDetailType(), registrationDetailViewLink);
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(registration.getBusinessPartner().getId())
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(messages)
                .attachments(notificationAttachments.getRegistrationCreatedAttachments(notificationLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, registration.getBusinessPartner().getBusinessPartnerId());
    }

    @Override
    public void sendExpirationWarningNotification(final Registration registration) {
        if (registration.getBusinessPartner() == null) {
            log.info("Skipping expiration warning notification for registration {} — no business partner linked.", registration.getBusinessId());
            return;
        }
        final var businessPartnerId = registration.getBusinessPartner().getId();
        final var detailType = registration.getDetailType();
        final var notificationLink = notificationProperties.registerApplicationUrl();
        final var formattedExpirationDate = registration.getExpiresOn().format(DATE_FORMAT);
        final String registrationDetailViewLink = generateRegistrationDetailViewLink(registration);
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(businessPartnerId)
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(notificationMessages.getExpirationWarningMessages(detailType, registration.getBusinessId(), formattedExpirationDate, registrationDetailViewLink))
                .attachments(notificationAttachments.getExpirationWarningAttachments(notificationLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info("Sent expiration warning notification for registration {}", registration.getBusinessId());
    }

    @Override
    public void sendExpirationNoticeNotification(final Registration registration) {
        if (registration.getBusinessPartner() == null) {
            log.info("Skipping expiration notice notification for registration {} — no business partner linked.", registration.getBusinessId());
            return;
        }
        final var businessPartnerId = registration.getBusinessPartner().getId();
        final var detailType = registration.getDetailType();
        final var notificationLink = notificationProperties.registerApplicationUrl();
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(businessPartnerId)
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(notificationMessages.getExpirationNoticeMessages(detailType, registration.getBusinessId()))
                .attachments(notificationAttachments.getExpirationNoticeAttachments(notificationLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info("Sent expiration notice notification for registration {}", registration.getBusinessId());
    }

    private String generateRegistrationDetailViewLink(final Registration registration) {
        final String subPathDetailType = registration.getType() == RegistrationType.MARK ? "mark-registrations" : "licence-registrations";
        return "%s/views/%s/%s".formatted(notificationProperties.registerApplicationUrl(), subPathDetailType, registration.getId());
    }

    @Override
    public void sendRegistrationRenewedNotification(final Registration registration) {
        final String registrationDetailViewLink = generateRegistrationDetailViewLink(registration);
        final var notificationLink = notificationProperties.registerApplicationUrl();
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(registration.getBusinessPartner().getId())
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(notificationMessages.getRegistrationRenewedMessages(registration.getDetailType(), registration.getBusinessId(), registrationDetailViewLink))
                .attachments(notificationAttachments.getRegistrationRenewedAttachments(notificationLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, registration.getBusinessPartner().getBusinessPartnerId());
    }

    @Override
    public void sendRegistrationDeletedNotification(final Registration registration, final RegistrationChangeTrigger trigger) {
        final String registrationDetailViewLink = generateRegistrationDetailViewLink(registration);
        final var notificationLink = notificationProperties.registerApplicationUrl();
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(registration.getBusinessPartner().getId())
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(notificationMessages.getRegistrationDeletedMessages(registration.getDetailType(), registration.getBusinessId(), registrationDetailViewLink, trigger))
                .attachments(notificationAttachments.getRegistrationDeletedAttachments(notificationLink, trigger))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, registration.getBusinessPartner().getBusinessPartnerId());
    }
}
