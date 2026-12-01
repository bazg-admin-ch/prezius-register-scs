package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class NotificationMessages {

    static final Map<String, Locale> SUPPORTED_LANGUAGES;

    static {
        final var supportedLanguages = new LinkedHashMap<String, Locale>();
        supportedLanguages.put("DE", Locale.GERMAN);
        supportedLanguages.put("FR", Locale.FRENCH);
        supportedLanguages.put("IT", Locale.ITALIAN);
        supportedLanguages.put("EN", Locale.ENGLISH);
        SUPPORTED_LANGUAGES = Collections.unmodifiableMap(supportedLanguages);
    }

    private final MessageSource messageSource;

    List<Message> getMarksAuthorizationsTransferredMessages() {
        return getMessages(
                "notification.marks-authorizations-transferred.subject",
                null,
                "notification.marks-authorizations-transferred.body",
                null
        );
    }

    List<Message> getRegistrationCreatedMessages(final RegistrationDetailType registrationDetailType, final String link) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> {
                    final var typeName = getDetailTypeLabel(registrationDetailType, language.getValue());
                    return createMessage(
                            language,
                            "notification.registration-created.subject",
                            null,
                            "notification.registration-created.body",
                            new Object[]{typeName, link}
                    );
                })
                .toList();
    }

    List<Message> getIndividualMeltersLicenceCreatedMessages(final String link) {
        return getMessages(
                "notification.registration-created.individual-melters-licence.subject",
                null,
                "notification.registration-created.individual-melters-licence.body",
                new Object[]{link}
        );
    }

    List<Message> getExpirationWarningMessages(final RegistrationDetailType detailType, final String businessId, final String expiresOn, final String link) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> {
                    final var typeName = getDetailTypeLabel(detailType, language.getValue());
                    return createMessage(
                            language,
                            "notification.expiration-warning.subject",
                            new Object[]{typeName},
                            "notification.expiration-warning.body",
                            new Object[]{typeName, businessId, expiresOn, link}
                    );
                })
                .toList();
    }

    List<Message> getExpirationNoticeMessages(final RegistrationDetailType detailType, final String businessId) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> {
                    final var typeName = getDetailTypeLabel(detailType, language.getValue());
                    return createMessage(
                            language,
                            "notification.expiration-notice.subject",
                            new Object[]{typeName},
                            "notification.expiration-notice.body",
                            new Object[]{typeName, businessId}
                    );
                })
                .toList();
    }

    List<Message> getRegistrationRenewedMessages(final RegistrationDetailType detailType, final String businessId, final String link) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> {
                    final var typeName = getDetailTypeLabel(detailType, language.getValue());
                    return createMessage(
                            language,
                            "notification.registration-renewed.subject",
                            null,
                            "notification.registration-renewed.body",
                            new Object[]{typeName, businessId, link}
                    );
                })
                .toList();
    }

    List<Message> getRegistrationDeletedMessages(final RegistrationDetailType detailType, final String businessId, final String link, final RegistrationChangeTrigger trigger) {
        final String messageKeyPrefix = trigger == RegistrationChangeTrigger.BP_UID_EXPIRATION
                ? "notification.bp-uid-expiration"
                : "notification.registration-deleted";
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> {
                    final var typeName = getDetailTypeLabel(detailType, language.getValue());
                    return createMessage(
                            language,
                            messageKeyPrefix + ".subject",
                            null,
                            messageKeyPrefix + ".body",
                            new Object[]{typeName, businessId, link}
                    );
                })
                .toList();
    }

    TranslatedString getDetailTypeName(final RegistrationDetailType type) {
        return new TranslatedString(
                getDetailTypeLabel(type, Locale.GERMAN),
                getDetailTypeLabel(type, Locale.ENGLISH),
                getDetailTypeLabel(type, Locale.FRENCH),
                getDetailTypeLabel(type, Locale.ITALIAN)
        );
    }

    String getDetailTypeLabel(final RegistrationDetailType type, final Locale locale) {
        return messageSource.getMessage("detail-type." + type.getName() + ".label", null, locale);
    }

    private List<Message> getMessages(final String subjectKey, final Object[] subjectArgs, final String bodyKey, final Object[] bodyArgs) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> createMessage(language, subjectKey, subjectArgs, bodyKey, bodyArgs))
                .toList();
    }

    private Message createMessage(final Map.Entry<String, Locale> language,
                                  final String subjectKey,
                                  final Object[] subjectArgs,
                                  final String bodyKey,
                                  final Object[] bodyArgs) {
        return Message.newBuilder()
                .setLanguageCode(language.getKey())
                .setSubject(messageSource.getMessage(subjectKey, subjectArgs, language.getValue()))
                .setBody(messageSource.getMessage(bodyKey, bodyArgs, language.getValue()))
                .build();
    }

    record TranslatedString(String de, String en, String fr, String it) {
    }
}
