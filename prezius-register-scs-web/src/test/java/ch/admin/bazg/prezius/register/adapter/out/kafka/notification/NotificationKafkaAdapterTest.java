package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommandPayload;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationKafkaAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final ResourceBundleMessageSource MESSAGE_SOURCE = createMessageSource();
    private static final NotificationMessages NOTIFICATION_MESSAGES = new NotificationMessages(MESSAGE_SOURCE);
    private static final NotificationAttachments NOTIFICATION_ATTACHMENTS = new NotificationAttachments(MESSAGE_SOURCE);
    private static final List<Map.Entry<String, Locale>> SUPPORTED_LANGUAGES = List.copyOf(NotificationMessages.SUPPORTED_LANGUAGES.entrySet());
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final Integer APPLICATION_ID = 1;
    private static final String BUSINESS_PARTNER_ROLE = "businessPartnerRole";
    private static final String REGISTER_APPLICATION_URL = "http://localhost:4200/register-service";

    @Mock
    private TransactionalOutbox transactionalOutbox;
    @Mock
    private NotificationProperties notificationProperties;

    private NotificationKafkaAdapter adapterUnderTest;

    @BeforeEach
    void setUp() {
        adapterUnderTest = new NotificationKafkaAdapter(
                transactionalOutbox,
                notificationProperties,
                NOTIFICATION_MESSAGES,
                NOTIFICATION_ATTACHMENTS
        );
    }

    @Test
    void sendMarksAuthorizationsTransferredNotification_whenCalled_thenCallTransactionalOutbox() {
        mockNotificationProperties();
        final String businessPartnerId = "1000012345";

        adapterUnderTest.sendMarksAuthorizationsTransferredNotification(businessPartnerId);

        final var payload = capturePayload();
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.marks-authorizations-transferred.subject",
                    null,
                    "notification.marks-authorizations-transferred.body",
                    null
            );
        }
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertAttachments(payload, "notification.marks-authorizations-transferred", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendRegistrationCreatedNotification_whenCalled_thenCallTransactionalOutbox() {
        mockNotificationProperties();
        final Registration registration = RegistrationGenerator.generateAsMark(r -> r.markType(MarkType.RESPONSIBILITY_MARK));
        final var expectedLink = REGISTER_APPLICATION_URL + "/views/mark-registrations/" + registration.getId();

        adapterUnderTest.sendRegistrationCreatedNotification(registration);

        final var payload = capturePayload();
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var locale = SUPPORTED_LANGUAGES.get(index).getValue();
            final var typeName = NOTIFICATION_MESSAGES.getDetailTypeLabel(registration.getDetailType(), locale);
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.registration-created.subject",
                    null,
                    "notification.registration-created.body",
                    new Object[]{typeName, expectedLink}
            );
        }
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertAttachments(payload, "notification.registration-created", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendRegistrationCreatedNotification_whenIndividualMeltersLicence_thenUsesSpecialTemplate() {
        mockNotificationProperties();
        final Registration registration = RegistrationGenerator.generateAsLicence(r -> r.licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE));
        final var expectedLink = REGISTER_APPLICATION_URL + "/views/licence-registrations/" + registration.getId();

        adapterUnderTest.sendRegistrationCreatedNotification(registration);

        final var payload = capturePayload();
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.registration-created.individual-melters-licence.subject",
                    null,
                    "notification.registration-created.individual-melters-licence.body",
                    new Object[]{expectedLink}
            );
        }
        assertAttachments(payload, "notification.registration-created", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendRegistrationRenewedNotification_whenCalled_thenCallTransactionalOutbox() {
        mockNotificationProperties();
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate();
        final Registration registration = RegistrationGenerator.generateAsMark(r -> r
                .markType(MarkType.RESPONSIBILITY_MARK)
                .businessPartner(businessPartner));
        final var expectedLink = REGISTER_APPLICATION_URL + "/views/mark-registrations/" + registration.getId();

        adapterUnderTest.sendRegistrationRenewedNotification(registration);

        final var payload = capturePayload();
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var locale = SUPPORTED_LANGUAGES.get(index).getValue();
            final var typeName = NOTIFICATION_MESSAGES.getDetailTypeLabel(registration.getDetailType(), locale);
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.registration-renewed.subject",
                    null,
                    "notification.registration-renewed.body",
                    new Object[]{typeName, registration.getBusinessId(), expectedLink}
            );
        }
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertAttachments(payload, "notification.registration-renewed", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendRegistrationDeletedNotification_whenCalled_thenCallTransactionalOutbox() {
        mockNotificationProperties();
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate();
        final Registration registration = RegistrationGenerator.generateAsMark(r -> r
                .markType(MarkType.RESPONSIBILITY_MARK)
                .businessPartner(businessPartner));
        final var expectedLink = REGISTER_APPLICATION_URL + "/views/mark-registrations/" + registration.getId();

        adapterUnderTest.sendRegistrationDeletedNotification(registration, RegistrationChangeTrigger.EMPLOYEE_ACTION);

        final var payload = capturePayload();
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var locale = SUPPORTED_LANGUAGES.get(index).getValue();
            final var typeName = NOTIFICATION_MESSAGES.getDetailTypeLabel(registration.getDetailType(), locale);
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.registration-deleted.subject",
                    null,
                    "notification.registration-deleted.body",
                    new Object[]{typeName, registration.getBusinessId(), expectedLink}
            );
        }
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertAttachments(payload, "notification.registration-deleted", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendRegistrationDeletedNotification_whenTriggeredByBusinessPartnerUidExpiration_thenUsesUidExpirationTemplate() {
        mockNotificationProperties();
        final OnboardedBusinessPartner businessPartner = OnboardedBusinessPartnerGenerator.generate();
        final Registration registration = RegistrationGenerator.generateAsLicence(r -> r
                .licenceType(LicenceType.PURCHASE_REGISTRATION)
                .businessPartner(businessPartner));
        final var expectedLink = REGISTER_APPLICATION_URL + "/views/licence-registrations/" + registration.getId();

        adapterUnderTest.sendRegistrationDeletedNotification(registration, RegistrationChangeTrigger.BP_UID_EXPIRATION);

        final var payload = capturePayload();
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var locale = SUPPORTED_LANGUAGES.get(index).getValue();
            final var typeName = NOTIFICATION_MESSAGES.getDetailTypeLabel(registration.getDetailType(), locale);
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.bp-uid-expiration.subject",
                    null,
                    "notification.bp-uid-expiration.body",
                    new Object[]{typeName, registration.getBusinessId(), expectedLink}
            );
        }
        assertAttachments(payload, "notification.bp-uid-expiration", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendExpirationWarningNotification_whenCalled_thenCallTransactionalOutbox() {
        mockNotificationProperties();
        final var registration = RegistrationGenerator.generateAsMark(r ->
                r.businessPartner(OnboardedBusinessPartnerGenerator.generate())
                        .expiresOn(LocalDate.of(2025, 6, 15)));
        final var expectedLink = REGISTER_APPLICATION_URL + "/views/mark-registrations/" + registration.getId();

        adapterUnderTest.sendExpirationWarningNotification(registration);

        final var payload = capturePayload();
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        final var formattedExpirationDate = registration.getExpiresOn().format(DATE_FORMAT);
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var locale = SUPPORTED_LANGUAGES.get(index).getValue();
            final var typeName = NOTIFICATION_MESSAGES.getDetailTypeLabel(registration.getDetailType(), locale);
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.expiration-warning.subject",
                    new Object[]{typeName},
                    "notification.expiration-warning.body",
                    new Object[]{typeName, registration.getBusinessId(), formattedExpirationDate, expectedLink}
            );
        }
        assertAttachments(payload, "notification.expiration-warning", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendExpirationWarningNotification_whenNoBusinessPartner_thenSkipNotification() {
        final var registration = RegistrationGenerator.generateAsMark(r -> r.businessPartner(null));

        adapterUnderTest.sendExpirationWarningNotification(registration);

        verifyNoInteractions(transactionalOutbox);
    }

    @Test
    void sendExpirationNoticeNotification_whenCalled_thenCallTransactionalOutbox() {
        mockNotificationProperties();
        final var registration = RegistrationGenerator.generateAsMark(r ->
                r.businessPartner(OnboardedBusinessPartnerGenerator.generate()));

        adapterUnderTest.sendExpirationNoticeNotification(registration);

        final var payload = capturePayload();
        assertThat(payload.getMessages()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var locale = SUPPORTED_LANGUAGES.get(index).getValue();
            final var typeName = NOTIFICATION_MESSAGES.getDetailTypeLabel(registration.getDetailType(), locale);
            assertMessage(
                    payload.getMessages().get(index),
                    index,
                    "notification.expiration-notice.subject",
                    new Object[]{typeName},
                    "notification.expiration-notice.body",
                    new Object[]{typeName, registration.getBusinessId()}
            );
        }
        assertAttachments(payload, "notification.expiration-notice", REGISTER_APPLICATION_URL);
    }

    @Test
    void sendExpirationNoticeNotification_whenNoBusinessPartner_thenSkipNotification() {
        final var registration = RegistrationGenerator.generateAsMark(r -> r.businessPartner(null));

        adapterUnderTest.sendExpirationNoticeNotification(registration);

        verifyNoInteractions(transactionalOutbox);
    }

    private static ResourceBundleMessageSource createMessageSource() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messageSource;
    }

    private void mockNotificationProperties() {
        when(notificationProperties.applicationId()).thenReturn(APPLICATION_ID);
        when(notificationProperties.businessPartnerRole()).thenReturn(BUSINESS_PARTNER_ROLE);
        when(notificationProperties.registerApplicationUrl()).thenReturn(REGISTER_APPLICATION_URL);
    }

    private NotificationCreateNotificationCommandPayload capturePayload() {
        final var argumentCaptor = ArgumentCaptor.forClass(NotificationCreateNotificationCommand.class);
        verify(transactionalOutbox).sendMessage(argumentCaptor.capture(), eq(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC));
        final var payload = argumentCaptor.getValue().getPayload();
        assertThat(payload).isNotNull();
        return payload;
    }

    private void assertMessage(final Message message,
                               final int languageIndex,
                               final String subjectKey,
                               final Object[] subjectArgs,
                               final String bodyKey,
                               final Object[] bodyArgs) {
        final var language = SUPPORTED_LANGUAGES.get(languageIndex);
        assertThat(message.getLanguageCode()).isEqualTo(language.getKey());
        assertThat(message.getSubject()).isEqualTo(resolve(subjectKey, language.getValue(), subjectArgs));
        assertThat(message.getBody()).isEqualTo(resolve(bodyKey, language.getValue(), bodyArgs));
    }

    private void assertAttachments(final NotificationCreateNotificationCommandPayload payload,
                                   final String notificationKey,
                                   final String expectedLink) {
        assertThat(payload.getAttachments()).hasSize(1);
        assertThat(payload.getAttachments().getFirst().getAttachment()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var language = SUPPORTED_LANGUAGES.get(index);
            final var attachment = payload.getAttachments().getFirst().getAttachment().get(index);
            assertThat(attachment.getLanguageCode()).isEqualTo(language.getKey());
            assertThat(attachment.getTitle()).isEqualTo(resolve(notificationKey + ".attachment.filename", language.getValue(), null));
            assertThat(attachment.getLink()).isEqualTo(expectedLink);
        }
    }

    private String resolve(final String key, final Locale locale, final Object[] args) {
        return MESSAGE_SOURCE.getMessage(key, args, locale);
    }
}
