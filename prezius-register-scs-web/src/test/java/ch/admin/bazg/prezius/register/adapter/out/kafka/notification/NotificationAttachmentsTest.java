package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachment;
import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationAttachmentsTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final String DEEP_LINK = "https://example.com/deep-link";
    private static final ResourceBundleMessageSource MESSAGE_SOURCE = createMessageSource();
    private static final NotificationAttachments NOTIFICATION_ATTACHMENTS = new NotificationAttachments(MESSAGE_SOURCE);
    private static final List<Map.Entry<String, Locale>> SUPPORTED_LANGUAGES = List.copyOf(NotificationMessages.SUPPORTED_LANGUAGES.entrySet());

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideNotificationTypes")
    void attachments_shouldContainOneGroupWithAllLanguages(final String notificationType,
                                                           final Function<String, List<Attachments>> attachmentsFunction) {
        final List<Attachments> result = attachmentsFunction.apply(DEEP_LINK);

        assertThat(result).hasSize(1);
        final List<Attachment> attachments = result.getFirst().getAttachment();
        assertThat(attachments).hasSize(SUPPORTED_LANGUAGES.size());
        for (int i = 0; i < SUPPORTED_LANGUAGES.size(); i++) {
            final var language = SUPPORTED_LANGUAGES.get(i);
            final var attachment = attachments.get(i);
            assertThat(attachment.getLanguageCode()).isEqualTo(language.getKey());
            assertThat(attachment.getTitle()).isEqualTo(
                    MESSAGE_SOURCE.getMessage("notification." + notificationType + ".attachment.filename", null, language.getValue()));
            assertThat(attachment.getLink()).isEqualTo(DEEP_LINK);
        }
    }

    private static Stream<Arguments> provideNotificationTypes() {
        return Stream.of(
                Arguments.of("marks-authorizations-transferred",
                        (Function<String, List<Attachments>>) NOTIFICATION_ATTACHMENTS::getMarksAuthorizationsTransferredAttachments),
                Arguments.of("registration-created",
                        (Function<String, List<Attachments>>) NOTIFICATION_ATTACHMENTS::getRegistrationCreatedAttachments),
                Arguments.of("expiration-warning",
                        (Function<String, List<Attachments>>) NOTIFICATION_ATTACHMENTS::getExpirationWarningAttachments),
                Arguments.of("expiration-notice",
                        (Function<String, List<Attachments>>) NOTIFICATION_ATTACHMENTS::getExpirationNoticeAttachments),
                Arguments.of("registration-renewed",
                        (Function<String, List<Attachments>>) NOTIFICATION_ATTACHMENTS::getRegistrationRenewedAttachments),
                Arguments.of("registration-deleted",
                        (Function<String, List<Attachments>>) link -> NOTIFICATION_ATTACHMENTS.getRegistrationDeletedAttachments(link, RegistrationChangeTrigger.EMPLOYEE_ACTION)),
                Arguments.of("bp-uid-expiration",
                        (Function<String, List<Attachments>>) link -> NOTIFICATION_ATTACHMENTS.getRegistrationDeletedAttachments(link, RegistrationChangeTrigger.BP_UID_EXPIRATION))
        );
    }

    private static ResourceBundleMessageSource createMessageSource() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messageSource;
    }
}
