package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationCreateNotificationCommandBuilderTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final String BUSINESS_PARTNER_ID = "1000012345";
    private static final ResourceBundleMessageSource MESSAGE_SOURCE = createMessageSource();
    private static final NotificationMessages NOTIFICATION_MESSAGES = new NotificationMessages(MESSAGE_SOURCE);
    private static final NotificationAttachments NOTIFICATION_ATTACHMENTS = new NotificationAttachments(MESSAGE_SOURCE);
    private static final List<Map.Entry<String, Locale>> SUPPORTED_LANGUAGES = List.copyOf(NotificationMessages.SUPPORTED_LANGUAGES.entrySet());

    @Test
    void build_whenValidBpId_thenSetParameters() {
        final Integer applicationId = 1;
        final String businessPartnerRole = "businessPartnerRole";
        final String notificationLink = "notificationLink";
        final List<Message> messages = NOTIFICATION_MESSAGES.getMarksAuthorizationsTransferredMessages();
        final List<Attachments> attachments = NOTIFICATION_ATTACHMENTS.getMarksAuthorizationsTransferredAttachments(notificationLink);

        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(BUSINESS_PARTNER_ID)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .messages(messages)
                .attachments(attachments)
                .build();

        assertThat(command.getIdentity().getIdempotenceId()).isNotBlank();

        assertThat(command.getPayload()).isNotNull();
        final var payload = command.getPayload();
        assertThat(payload.getApplicationID()).isEqualTo(applicationId);
        assertThat(payload.getNotificationTypeUUID()).isNotBlank();
        assertThat(payload.getValidTo()).isEqualTo(LocalDate.now().plusYears(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        assertThat(payload.getValidFrom()).isEqualTo(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        assertThat(payload.getAttachments()).hasSize(1);
        assertThat(payload.getAttachments().getFirst().getAttachment()).hasSize(SUPPORTED_LANGUAGES.size());
        for (int index = 0; index < SUPPORTED_LANGUAGES.size(); index++) {
            final var language = SUPPORTED_LANGUAGES.get(index);
            final var attachment = payload.getAttachments().getFirst().getAttachment().get(index);
            assertThat(attachment.getLanguageCode()).isEqualTo(language.getKey());
            assertThat(attachment.getTitle()).isEqualTo(resolve("notification.marks-authorizations-transferred.attachment.filename", language.getValue(), null));
            assertThat(attachment.getLink()).isEqualTo(notificationLink);
        }
        assertThat(payload.getMessages()).isEqualTo(messages);
        assertThat(payload.getTarget()).isNotNull();
        assertThat(payload.getTarget().getBusinessPartnerForeignIDs()).hasSize(1).isEqualTo(List.of(BUSINESS_PARTNER_ID));
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).hasSize(1).isEqualTo(List.of(businessPartnerRole));
    }

    @ParameterizedTest
    @MethodSource("provideInvalidInput")
    void build_whenInvalidInput_thenThrowException(final String businessPartnerId,
                                                   final Integer applicationId,
                                                   final String businessPartnerRole,
                                                   final List<Message> messages,
                                                   final List<Attachments> attachments) {
        assertThrows(AvroMessageBuilderException.class, () -> NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(businessPartnerId)
                .applicationId(applicationId)
                .businessPartnerRole(businessPartnerRole)
                .messages(messages)
                .attachments(attachments)
                .build());
    }

    private static Stream<Arguments> provideInvalidInput() {
        final var messages = NOTIFICATION_MESSAGES.getMarksAuthorizationsTransferredMessages();
        final var attachments = NOTIFICATION_ATTACHMENTS.getMarksAuthorizationsTransferredAttachments("notificationLink");
        final var tooFewMessages = messages.subList(0, messages.size() - 1);
        final var tooFewAttachments = List.<Attachments>of();
        return Stream.of(
                Arguments.of(null, 1, "businessPartnerRole", messages, attachments),
                Arguments.of(BUSINESS_PARTNER_ID, null, "businessPartnerRole", messages, attachments),
                Arguments.of(BUSINESS_PARTNER_ID, 1, null, messages, attachments),
                Arguments.of(BUSINESS_PARTNER_ID, 1, " ", messages, attachments),
                Arguments.of(BUSINESS_PARTNER_ID, 1, "businessPartnerRole", tooFewMessages, tooFewAttachments),
                Arguments.of(BUSINESS_PARTNER_ID, 1, "businessPartnerRole", messages, tooFewAttachments),
                Arguments.of(BUSINESS_PARTNER_ID, 1, "businessPartnerRole", null, attachments),
                Arguments.of(BUSINESS_PARTNER_ID, 1, "businessPartnerRole", messages, null)
        );
    }

    private static ResourceBundleMessageSource createMessageSource() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messageSource;
    }

    private static String resolve(final String key, final Locale locale, final Object[] args) {
        return MESSAGE_SOURCE.getMessage(key, args, locale);
    }
}
