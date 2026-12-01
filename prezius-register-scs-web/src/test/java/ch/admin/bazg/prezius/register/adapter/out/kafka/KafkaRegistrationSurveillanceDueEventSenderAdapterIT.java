package ch.admin.bazg.prezius.register.adapter.out.kafka;

import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEvent;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventPayload;
import ch.admin.bazg.prezius.PreziusRegistrationSurveillanceDueEventReferences;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class KafkaRegistrationSurveillanceDueEventSenderAdapterIT extends ITBase {

    @Autowired
    KafkaRegistrationSurveillanceDueEventSenderAdapter adapter;
    @MockitoBean
    TransactionalOutbox outbox;
    @MockitoSpyBean
    RegistrationSurveillanceDueMapper registrationSurveillanceDueMapper;
    ArgumentCaptor<PreziusRegistrationSurveillanceDueEvent> eventCaptor = ArgumentCaptor.forClass(PreziusRegistrationSurveillanceDueEvent.class);

    @Test
    void whenRegistrationSurveillanceIsDue_thenAvroEventIsBuiltAndPublished() {
        final Registration triggeringRegistration = RegistrationGenerator.generateAsLicence();
        final List<Registration> businessPartnerRegistrations = List.of(triggeringRegistration);
        final PreziusRegistrationSurveillanceDueEventReferences references = mock();
        final PreziusRegistrationSurveillanceDueEventPayload payload = mock();
        doReturn(references).when(registrationSurveillanceDueMapper).toAvroReferences(triggeringRegistration);
        doReturn(payload).when(registrationSurveillanceDueMapper).toAvroPayload(businessPartnerRegistrations);

        adapter.sendRegistrationSurveillanceDueEvent(triggeringRegistration, businessPartnerRegistrations);

        verify(outbox).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationSurveillanceDueEvent.TypeRef.DEFAULT_TOPIC));
        assertWith(eventCaptor.getValue(), event -> {
            assertThat(event).isNotNull();
            assertThat(event.getReferences()).isEqualTo(references);
            assertThat(event.getPayload()).isEqualTo(payload);
            assertThat(event.getIdentity().getIdempotenceId()).isNotBlank();
        });
    }

    @Test
    void whenRegistrationSurveillanceIsDue_thenIdempotenceIdIsRandomlyGenerated() {
        final Registration triggeringRegistration = RegistrationGenerator.generateAsLicence();
        final List<Registration> businessPartnerRegistrations = List.of(triggeringRegistration);
        doReturn(mock(PreziusRegistrationSurveillanceDueEventReferences.class)).when(registrationSurveillanceDueMapper).toAvroReferences(any());
        doReturn(mock(PreziusRegistrationSurveillanceDueEventPayload.class)).when(registrationSurveillanceDueMapper).toAvroPayload(any());

        adapter.sendRegistrationSurveillanceDueEvent(triggeringRegistration, businessPartnerRegistrations);
        adapter.sendRegistrationSurveillanceDueEvent(triggeringRegistration, businessPartnerRegistrations);

        verify(outbox, times(2)).sendMessage(eventCaptor.capture(), eq(PreziusRegistrationSurveillanceDueEvent.TypeRef.DEFAULT_TOPIC));
        final var idempotenceIds = eventCaptor.getAllValues().stream().map(event -> event.getIdentity().getIdempotenceId()).toList();
        assertThat(idempotenceIds).doesNotHaveDuplicates();
    }

}
