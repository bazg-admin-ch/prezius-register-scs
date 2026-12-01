package ch.admin.bazg.prezius.register.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommandPayload;
import ch.admin.bazg.notification.infrastructure.kafka.event.Target;
import ch.admin.bit.jeap.command.avro.AvroCommandBuilder;
import ch.admin.bit.jeap.messaging.avro.AvroMessageBuilderException;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Getter
class NotificationCreateNotificationCommandBuilder extends AvroCommandBuilder<NotificationCreateNotificationCommandBuilder, NotificationCreateNotificationCommand> {

    public static final String SYSTEM_NAME = "PREZIUS";
    public static final String SERVICE_NAME = "prezius-register-scs";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String DEFAULT_NOTIFICATION_TYPE = "f33d3ebd-2c86-4850-9e72-55f6f15049b8";

    private String businessPartnerId;
    private Integer applicationId;
    private String businessPartnerRole;
    private List<Message> messages;
    private List<Attachments> attachments;

    private NotificationCreateNotificationCommandBuilder() {
        super(NotificationCreateNotificationCommand::new);
    }

    public static NotificationCreateNotificationCommandBuilder create() {
        return new NotificationCreateNotificationCommandBuilder();
    }

    @Override
    protected String getServiceName() {
        return SERVICE_NAME;
    }

    @Override
    protected String getSystemName() {
        return SYSTEM_NAME;
    }

    @Override
    protected NotificationCreateNotificationCommandBuilder self() {
        return this;
    }

    public NotificationCreateNotificationCommandBuilder businessPartnerId(final String businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
        return this;
    }

    public NotificationCreateNotificationCommandBuilder applicationId(final Integer applicationId) {
        this.applicationId = applicationId;
        return this;
    }

    public NotificationCreateNotificationCommandBuilder businessPartnerRole(final String businessPartnerRole) {
        this.businessPartnerRole = businessPartnerRole;
        return this;
    }

    public NotificationCreateNotificationCommandBuilder messages(final List<Message> messages) {
        this.messages = messages;
        return this;
    }

    public NotificationCreateNotificationCommandBuilder attachments(final List<Attachments> attachments) {
        this.attachments = attachments;
        return this;
    }

    @Override
    public NotificationCreateNotificationCommand build() {
        if (this.businessPartnerId == null) {
            throw AvroMessageBuilderException.propertyNull("NotificationCreateNotificationCommandBuilder.businessPartnerId");
        }
        if (this.applicationId == null) {
            throw AvroMessageBuilderException.propertyNull("NotificationCreateNotificationCommandBuilder.applicationId");
        }
        if (StringUtils.isBlank(this.businessPartnerRole)) {
            throw AvroMessageBuilderException.propertyNull("NotificationCreateNotificationCommandBuilder.businessPartnerRole");
        }
        if (messages == null || messages.size() != NotificationMessages.SUPPORTED_LANGUAGES.size()) {
            throw AvroMessageBuilderException.propertyNull("NotificationCreateNotificationCommandBuilder.messages");
        }
        if (attachments == null || attachments.isEmpty()) {
            throw AvroMessageBuilderException.propertyNull("NotificationCreateNotificationCommandBuilder.attachments");
        }

        this.idempotenceId(UUID.randomUUID().toString());

        final var payload = NotificationCreateNotificationCommandPayload.newBuilder()
                .setNotificationTypeUUID(DEFAULT_NOTIFICATION_TYPE)
                .setApplicationID(applicationId)
                .setValidTo(LocalDate.now().plusYears(1).format(DATE_FORMAT))
                .setValidFrom(LocalDate.now().format(DATE_FORMAT))
                .setMessages(messages)
                .setTarget(buildTarget())
                .setAttachments(attachments)
                .build();

        setPayload(payload);

        return super.build();

    }

    private Target buildTarget() {
        return Target.newBuilder()
                .setBusinessPartnerForeignIDs(List.of(businessPartnerId))
                .setProfileGroupForeignIDs(List.of(businessPartnerRole))
                .build();
    }
}
