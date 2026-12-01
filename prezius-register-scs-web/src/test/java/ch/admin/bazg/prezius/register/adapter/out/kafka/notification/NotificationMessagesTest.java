package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationMessagesTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final ResourceBundleMessageSource MESSAGE_SOURCE = createMessageSource();
    private static final NotificationMessages NOTIFICATION_MESSAGES = new NotificationMessages(MESSAGE_SOURCE);
    private static final List<Map.Entry<String, Locale>> SUPPORTED_LANGUAGES = List.copyOf(NotificationMessages.SUPPORTED_LANGUAGES.entrySet());
    private static final String LINK = "https://example.test/details";
    private static final String BUSINESS_ID = "PM123";
    private static final String EXPIRES_ON = "15.06.2025";

    @Test
    void getMarksAuthorizationsTransferredMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getMarksAuthorizationsTransferredMessages(),
                "notification.marks-authorizations-transferred.subject",
                null,
                "notification.marks-authorizations-transferred.body",
                null,
                null
        );
    }

    @Test
    void getRegistrationCreatedMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getRegistrationCreatedMessages(MarkType.RESPONSIBILITY_MARK, LINK),
                "notification.registration-created.subject",
                null,
                "notification.registration-created.body",
                new Object[]{LINK},
                MarkType.RESPONSIBILITY_MARK
        );
    }

    @Test
    void getRegistrationCreatedMessages_thenPreserveApostrophes() {
        final var messages = NOTIFICATION_MESSAGES.getRegistrationCreatedMessages(MarkType.RESPONSIBILITY_MARK, LINK);

        assertThat(messages.get(1).getBody()).contains("l'application");
        assertThat(messages.get(2).getBody()).contains("dell'applicazione");
        assertThat(messages.get(3).getBody()).contains("'Login'");
    }

    @Test
    void getIndividualMeltersLicenceCreatedMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getIndividualMeltersLicenceCreatedMessages(LINK),
                "notification.registration-created.individual-melters-licence.subject",
                null,
                "notification.registration-created.individual-melters-licence.body",
                new Object[]{LINK},
                null
        );
    }

    @Test
    void getExpirationWarningMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getExpirationWarningMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID, EXPIRES_ON, LINK),
                "notification.expiration-warning.subject",
                new Object[]{BUSINESS_ID, EXPIRES_ON},
                "notification.expiration-warning.body",
                new Object[]{BUSINESS_ID, EXPIRES_ON, LINK},
                MarkType.RESPONSIBILITY_MARK
        );
    }

    @Test
    void getExpirationNoticeMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getExpirationNoticeMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID),
                "notification.expiration-notice.subject",
                new Object[]{BUSINESS_ID},
                "notification.expiration-notice.body",
                new Object[]{BUSINESS_ID},
                MarkType.RESPONSIBILITY_MARK
        );
    }

    @Test
    void getRegistrationRenewedMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getRegistrationRenewedMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID, LINK),
                "notification.registration-renewed.subject",
                null,
                "notification.registration-renewed.body",
                new Object[]{BUSINESS_ID, LINK},
                MarkType.RESPONSIBILITY_MARK
        );
    }

    @Test
    void getRegistrationRenewedAndExpirationNoticeMessages_thenPreserveApostrophes() {
        final var renewedMessages = NOTIFICATION_MESSAGES.getRegistrationRenewedMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID, LINK);
        final var expirationNoticeMessages = NOTIFICATION_MESSAGES.getExpirationNoticeMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID);

        assertThat(renewedMessages.get(1).getBody()).contains("d'informations");
        assertThat(expirationNoticeMessages.get(2).getBody()).contains("all'Ufficio");
    }

    @Test
    void getRegistrationDeletedMessages_thenResolveAllLanguages() {
        assertMessages(
                NOTIFICATION_MESSAGES.getRegistrationDeletedMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID, LINK, RegistrationChangeTrigger.EMPLOYEE_ACTION),
                "notification.registration-deleted.subject",
                null,
                "notification.registration-deleted.body",
                new Object[]{BUSINESS_ID, LINK},
                MarkType.RESPONSIBILITY_MARK
        );
    }

    @Test
    void getRegistrationDeletedMessages_thenBodyContainsTypeCommaNumberAndBazgSignatureBlock() {
        final var messages = NOTIFICATION_MESSAGES.getRegistrationDeletedMessages(MarkType.RESPONSIBILITY_MARK, BUSINESS_ID, LINK, RegistrationChangeTrigger.EMPLOYEE_ACTION);
        final var typeNameDe = NOTIFICATION_MESSAGES.getDetailTypeLabel(MarkType.RESPONSIBILITY_MARK, Locale.GERMAN);

        assertThat(messages.get(0).getBody())
                .contains("%s, %s".formatted(typeNameDe, BUSINESS_ID))
                .contains("emk.info@bazg.admin.ch")
                .contains("Bundesamt für Zoll und Grenzsicherheit BAZG")
                .contains("Zentralamt für Edelmetallkontrolle");
        assertThat(messages.get(1).getBody())
                .contains("emk.info@bazg.admin.ch")
                .contains("Office fédéral de la douane et de la sécurité des frontières OFDF");
        assertThat(messages.get(2).getBody())
                .contains("emk.info@bazg.admin.ch")
                .contains("Ufficio federale della dogana e della sicurezza dei confini UDSC");
        assertThat(messages.get(3).getBody())
                .contains("emk.info@bazg.admin.ch")
                .contains("Federal Office for Customs and Border Security FOCBS");
    }

    @Test
    void getRegistrationDeletedMessages_whenTriggeredByBusinessPartnerUidExpiration_thenUsesUidExpirationTemplate() {
        assertMessages(
                NOTIFICATION_MESSAGES.getRegistrationDeletedMessages(LicenceType.PURCHASE_REGISTRATION, BUSINESS_ID, LINK, RegistrationChangeTrigger.BP_UID_EXPIRATION),
                "notification.bp-uid-expiration.subject",
                null,
                "notification.bp-uid-expiration.body",
                new Object[]{BUSINESS_ID, LINK},
                LicenceType.PURCHASE_REGISTRATION
        );
    }

    @Test
    void getDetailTypeName_thenResolveAllLanguages() {
        final var translatedString = NOTIFICATION_MESSAGES.getDetailTypeName(MarkType.RESPONSIBILITY_MARK);

        assertThat(translatedString.de()).isEqualTo(resolve("detail-type.RESPONSIBILITY_MARK.label", Locale.GERMAN));
        assertThat(translatedString.en()).isEqualTo(resolve("detail-type.RESPONSIBILITY_MARK.label", Locale.ENGLISH));
        assertThat(translatedString.fr()).isEqualTo(resolve("detail-type.RESPONSIBILITY_MARK.label", Locale.FRENCH));
        assertThat(translatedString.it()).isEqualTo(resolve("detail-type.RESPONSIBILITY_MARK.label", Locale.ITALIAN));
    }

    @ParameterizedTest
    @MethodSource("provideDetailTypes")
    void getDetailTypeLabel_whenCalledForAllDetailTypesAndLanguages_thenResolveValues(final RegistrationDetailType registrationDetailType) {
        for (final var language : SUPPORTED_LANGUAGES) {
            assertThat(NOTIFICATION_MESSAGES.getDetailTypeLabel(registrationDetailType, language.getValue()))
                    .isEqualTo(resolve("detail-type." + registrationDetailType.getName() + ".label", language.getValue()));
        }
    }

    private void assertMessages(final List<Message> messages,
                                final String subjectKey,
                                final Object[] subjectTailArgs,
                                final String bodyKey,
                                final Object[] bodyTailArgs,
                                final RegistrationDetailType registrationDetailType) {
        assertThat(messages).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var language = SUPPORTED_LANGUAGES.get(index);
            final var typeName = registrationDetailType == null ? null : NOTIFICATION_MESSAGES.getDetailTypeLabel(registrationDetailType, language.getValue());
            final var subjectArgs = prepend(typeName, subjectTailArgs);
            final var bodyArgs = prepend(typeName, bodyTailArgs);
            assertThat(messages.get(index).getLanguageCode()).isEqualTo(language.getKey());
            assertThat(messages.get(index).getSubject()).isEqualTo(resolve(subjectKey, language.getValue(), subjectArgs));
            assertThat(messages.get(index).getBody()).isEqualTo(resolve(bodyKey, language.getValue(), bodyArgs));
        }
    }

    private static Object[] prepend(final String head, final Object[] tail) {
        if (head == null) {
            return tail;
        }
        if (tail == null || tail.length == 0) {
            return new Object[]{head};
        }
        final var args = new Object[tail.length + 1];
        args[0] = head;
        System.arraycopy(tail, 0, args, 1, tail.length);
        return args;
    }

    private static Stream<RegistrationDetailType> provideDetailTypes() {
        return Stream.of(
                MarkType.RESPONSIBILITY_MARK,
                MarkType.MELTERS_MARK,
                MarkType.INDIVIDUAL_MELTERS_MARK,
                MarkType.ASSAYERS_MARK,
                MarkType.COLLECTIVE_RESPONSIBILITY_MARK,
                LicenceType.MELTERS_LICENCE,
                LicenceType.INDIVIDUAL_MELTERS_LICENCE,
                LicenceType.ASSAYER_LICENCE,
                LicenceType.PURCHASE_LICENCE,
                LicenceType.PURCHASE_REGISTRATION,
                LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING,
                AgreementType.AGREEMENT_TYPE_ONE,
                AgreementType.AGREEMENT_TYPE_TWO
        );
    }

    private static ResourceBundleMessageSource createMessageSource() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messageSource;
    }

    private static String resolve(final String key, final Locale locale) {
        return resolve(key, locale, null);
    }

    private static String resolve(final String key, final Locale locale, final Object[] args) {
        return MESSAGE_SOURCE.getMessage(key, args, locale);
    }
}
