package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaRegistrationCreatedEventSenderAdapterIT extends ITBase {
    @Autowired
    KafkaRegistrationCreatedEventSenderAdapter adapter;
    @MockitoBean
    TransactionalOutbox outbox;
    @MockitoSpyBean
    RegistrationCreatedMapper registrationCreatedMapper;
    ArgumentCaptor<PreziusRegistrationCreatedEvent> eventCaptor = ArgumentCaptor.forClass(PreziusRegistrationCreatedEvent.class);

    @Test
    void whenRegistrationIsCreated_thenAvroEventIsBuiltAndPublished() {
        final Registration registration = RegistrationGenerator.generateAsLicence();
        final PreziusRegistrationCreatedEventReferences references = mock();
        doReturn(references).when(registrationCreatedMapper).toAvroReferences(eq(registration), anyBoolean(), any());

        adapter.sendRegistrationCreatedEvent(registration, UUID.randomUUID(), false);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getReferences()).isEqualTo(references);
        });
    }

    @Test
    void whenMarkRegistrationIsCreated_thenAvroEventIsBuiltAndPublished() {
        final Registration registration = RegistrationGenerator.generateAsMark();
        final UUID applicationId = UUID.randomUUID();
        final PreziusRegistrationCreatedEventReferences references = mock();
        when(registrationCreatedMapper.toAvroReferences(registration, true, applicationId)).thenReturn(references);

        adapter.sendRegistrationCreatedEvent(registration, applicationId, true);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getReferences()).isEqualTo(references);
        });
    }

    @Test
    void whenRegistrationIsCreated_thenIdempotenceIdIsSetCorrectly() {
        final Registration registration = RegistrationGenerator.generateAsMark(licenceRegistrationBuilder ->licenceRegistrationBuilder.modifiedAt(LocalDateTime.now()));
        final PreziusRegistrationCreatedEventReferences references = mock();
        doReturn(references).when(registrationCreatedMapper).toAvroReferences(eq(registration), anyBoolean(), any());

        adapter.sendRegistrationCreatedEvent(registration, UUID.randomUUID(), false);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getIdentity().getIdempotenceId()).isEqualTo(registration.getId().toString());
        });
    }

}
