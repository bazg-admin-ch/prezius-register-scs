package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

class KafkaRegistrationDocumentOutdatedEventSenderAdapterIT extends ITBase {

    @Autowired
    private KafkaRegistrationDocumentOutdatedEventSenderAdapter adapter;
    @MockitoBean
    private TransactionalOutbox outbox;

    @Test
    void whenRegistrationDocumentIsOutdated_thenAvroEventIsBuiltAndPublished() {
        final Registration registration = RegistrationGenerator.generateAsLicence();
        final ArgumentCaptor<PreziusRegistrationDocumentOutdatedEvent> eventCaptor =
                ArgumentCaptor.forClass(PreziusRegistrationDocumentOutdatedEvent.class);

        adapter.sendRegistrationDocumentOutdatedEvent(registration);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationDocumentOutdatedEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event.getReferences().getRegistrationReference()).isNotNull();
            assertThat(event.getReferences().getRegistrationReference().getRegistrationId()).isEqualTo(registration.getId().toString());
            assertThat(event.getReferences().getRegistrationReference().getBusinessId()).isEqualTo(registration.getBusinessId());
            assertThat(UUID.fromString(event.getIdentity().getIdempotenceId())).isNotNull();
        });
    }
}
