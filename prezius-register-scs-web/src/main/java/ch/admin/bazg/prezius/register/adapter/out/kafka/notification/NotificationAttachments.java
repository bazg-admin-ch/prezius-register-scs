package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachment;
import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class NotificationAttachments {

    private final MessageSource messageSource;

    List<Attachments> getMarksAuthorizationsTransferredAttachments(final String deepLink) {
        return getAttachments("notification.marks-authorizations-transferred", deepLink);
    }

    List<Attachments> getRegistrationCreatedAttachments(final String deepLink) {
        return getAttachments("notification.registration-created", deepLink);
    }

    List<Attachments> getExpirationWarningAttachments(final String deepLink) {
        return getAttachments("notification.expiration-warning", deepLink);
    }

    List<Attachments> getExpirationNoticeAttachments(final String deepLink) {
        return getAttachments("notification.expiration-notice", deepLink);
    }

    List<Attachments> getRegistrationRenewedAttachments(final String deepLink) {
        return getAttachments("notification.registration-renewed", deepLink);
    }

    List<Attachments> getRegistrationDeletedAttachments(final String deepLink, final RegistrationChangeTrigger trigger) {
        final String notificationKey = trigger == RegistrationChangeTrigger.BP_UID_EXPIRATION
                ? "notification.bp-uid-expiration"
                : "notification.registration-deleted";
        return getAttachments(notificationKey, deepLink);
    }

    private List<Attachments> getAttachments(final String notificationKey, final String deepLink) {
        List<Attachment> attachments = NotificationMessages.SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> buildAttachment(notificationKey, language, deepLink))
                .toList();
        return List.of(Attachments.newBuilder()
                .setAttachment(attachments)
                .build());
    }

    private Attachment buildAttachment(final String notificationKey,
                                       final Map.Entry<String, Locale> language,
                                       final String deepLink) {
        return Attachment.newBuilder()
                .setLanguageCode(language.getKey())
                .setTitle(messageSource.getMessage(notificationKey + ".attachment.filename", null, language.getValue()))
                .setLink(deepLink)
                .build();
    }
}
