package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.command.registration.v1.PreziusPublishRegistrationCommand;
import ch.admin.bazg.prezius.command.registration.v1.RegistrationPublicationTriggerType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class KafkaPublishRegistrationCommandSenderAdapterIT extends ITBase {
    @Autowired
    KafkaPublishRegistrationCommandSenderAdapter adapter;
    @MockitoBean
    TransactionalOutbox outbox;
    ArgumentCaptor<PreziusPublishRegistrationCommand> commandCaptor = ArgumentCaptor.forClass(PreziusPublishRegistrationCommand.class);

    @Test
    void whenCommandIsSent_thenReferencesAndPayloadAreMapped() {
        final Registration registration = RegistrationGenerator.generateAsMark();
        final UUID applicationId = UUID.randomUUID();

        adapter.sendPublishRegistrationCommand(registration, RegistrationChangeType.RENEWAL, applicationId);

        verify(outbox).sendMessage(commandCaptor.capture(), eq(PreziusPublishRegistrationCommand.TypeRef.DEFAULT_TOPIC));
        final var command = commandCaptor.getValue();
        assertThat(command.getReferences().getRegistrationReference().getRegistrationId()).isEqualTo(registration.getId().toString());
        assertThat(command.getPayload().getTriggerType()).isEqualTo(RegistrationPublicationTriggerType.RENEWAL);
        assertThat(command.getPayload().getTriggeredByApplicationId()).isEqualTo(applicationId.toString());
    }

    @Test
    void whenNoApplicationTriggered_thenApplicationIdIsNull() {
        adapter.sendPublishRegistrationCommand(RegistrationGenerator.generateAsMark(), RegistrationChangeType.DELETION, null);

        verify(outbox).sendMessage(commandCaptor.capture(), eq(PreziusPublishRegistrationCommand.TypeRef.DEFAULT_TOPIC));
        assertThat(commandCaptor.getValue().getPayload().getTriggeredByApplicationId()).isNull();
    }

    @Test
    void whenTwoCommandsAreSentForSameRegistration_thenIdempotenceIdsDiffer() {
        final Registration registration = RegistrationGenerator.generateAsMark();

        adapter.sendPublishRegistrationCommand(registration, RegistrationChangeType.RENEWAL, null);
        adapter.sendPublishRegistrationCommand(registration, RegistrationChangeType.DELETION, null);

        verify(outbox, times(2)).sendMessage(commandCaptor.capture(), eq(PreziusPublishRegistrationCommand.TypeRef.DEFAULT_TOPIC));
        final var ids = commandCaptor.getAllValues().stream().map(c -> c.getIdentity().getIdempotenceId()).toList();
        assertThat(ids).doesNotHaveDuplicates().allSatisfy(id -> assertThat(UUID.fromString(id)).isNotNull());
    }
}
