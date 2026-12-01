package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaRegistrationUpdatedEventSenderAdapterIT extends ITBase {

    @Autowired
    KafkaRegistrationUpdatedEventSenderAdapter adapter;
    @MockitoBean
    TransactionalOutbox outbox;
    @MockitoSpyBean
    RegistrationUpdatedMapper registrationUpdatedMapper;
    ArgumentCaptor<PreziusRegistrationUpdatedEvent> eventCaptor = ArgumentCaptor.forClass(PreziusRegistrationUpdatedEvent.class);

    @Test
    void whenRegistrationIsUpdated_thenAvroEventIsBuiltAndPublished() {
        final Registration registration = RegistrationGenerator.generateAsLicence();
        final UUID applicationId = UUID.randomUUID();
        final PreziusRegistrationUpdatedEventReferences references = mock();
        when(registrationUpdatedMapper.toAvroReferences(registration, applicationId)).thenReturn(references);

        adapter.sendRegistrationUpdatedEvent(registration, applicationId);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationUpdatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getReferences()).isEqualTo(references);
        });
    }

    @Test
    void givenNoApplicationId_whenRegistrationIsUpdated_thenEventContainsEmptyApplicationId() {
        final Registration registration = RegistrationGenerator.generateAsLicence();

        adapter.sendRegistrationUpdatedEvent(registration);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationUpdatedEvent.TypeRef.DEFAULT_TOPIC));
        assertThat(eventCaptor.getValue()
                              .getReferences()
                              .getRegistrationReference()
                              .getUpdatedByApplicationId()).isNull();
    }

    @Test
    void whenMarkRegistrationIsUpdated_thenAvroEventIsBuiltAndPublished() {
        final Registration registration = RegistrationGenerator.generateAsMark();
        final UUID applicationId = UUID.randomUUID();
        final PreziusRegistrationUpdatedEventReferences references = mock();
        when(registrationUpdatedMapper.toAvroReferences(registration, applicationId)).thenReturn(references);

        adapter.sendRegistrationUpdatedEvent(registration, applicationId);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationUpdatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getReferences()).isEqualTo(references);
        });
    }

    @Test
    void whenRegistrationIsUpdated_thenIdempotenceIdIsSetCorrectly() {
        final Registration registration = RegistrationGenerator.generateAsMark(licenceRegistrationBuilder ->licenceRegistrationBuilder.modifiedAt(LocalDateTime.now()));
        final UUID applicationId = UUID.randomUUID();
        final PreziusRegistrationUpdatedEventReferences references = mock();
        when(registrationUpdatedMapper.toAvroReferences(registration, applicationId)).thenReturn(references);

        adapter.sendRegistrationUpdatedEvent(registration, applicationId);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationUpdatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getIdentity().getIdempotenceId()).isNotNull();
            assertThat(UUID.fromString(event.getIdentity().getIdempotenceId())).isNotNull();
        });
    }


}
