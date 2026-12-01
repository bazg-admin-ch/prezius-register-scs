package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.event.application.PreziusApplicationApprovedEvent;
import ch.admin.bazg.prezius.event.bpmatching.PreziusBusinessPartnerMatchedEvent;
import ch.admin.bazg.prezius.register.common.generators.event.DatahubBusinessPartnerCreatedEventGenerator;
import ch.admin.bazg.prezius.register.common.generators.event.DatahubBusinessPartnerUpdatedEventGenerator;
import ch.admin.bazg.prezius.register.common.generators.event.PreziusApplicationApprovedEventGenerator;
import ch.admin.bazg.prezius.register.common.generators.event.PreziusBusinessPartnerMatchedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.AvroMessage;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.admin.ezv.datahub.businesspartner.infrastructure.kafka.event.DatahubBusinesspartnerCreatedEvent;
import ch.admin.ezv.datahub.businesspartner.infrastructure.kafka.event.DatahubBusinesspartnerUpdatedEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@SuppressWarnings("unchecked")
@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @InjectMocks
    private KafkaEventConsumer consumerUnderTest;

    @Mock
    private DatahubBusinessPartnerCreatedEventAdapter datahubBusinesspartnerCreatedEventAdapter;
    @Mock
    private DatahubBusinessPartnerUpdatedEventAdapter datahubBusinesspartnerUpdatedEventAdapter;
    @Mock
    private PreziusApplicationApprovedEventAdapter preziusApplicationApprovedEventAdapter;
    @Mock
    private PreziusBusinessPartnerMatchedEventAdapter preziusBusinessPartnerMatchedEventAdapter;
    @Mock
    private Acknowledgment ack;

    @Mock
    private PreziusMessageConsumer preziusMessageConsumer;


    @Test
    void whenConsumeDatahubBusinessPartnerCreatedEvent_thenCallAdapter() {
        final DatahubBusinessPartnerCreatedEventGenerator generator = new DatahubBusinessPartnerCreatedEventGenerator();
        final DatahubBusinesspartnerCreatedEvent event = generator.generate("12345");

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(datahubBusinesspartnerCreatedEventAdapter).process(event);
    }

    @Test
    void whenConsumeDatahubBusinessPartnerUpdatedEvent_thenCallAdapter() {
        final DatahubBusinessPartnerUpdatedEventGenerator generator = new DatahubBusinessPartnerUpdatedEventGenerator();
        final DatahubBusinesspartnerUpdatedEvent event = generator.generate("12345");

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(datahubBusinesspartnerUpdatedEventAdapter).process(event);
    }


    @Test
    void whenConsumePreziusApplicationApprovedEvent_thenCallAdapter() {
        final PreziusApplicationApprovedEventGenerator generator = new PreziusApplicationApprovedEventGenerator();
        final PreziusApplicationApprovedEvent event = generator.generate("12345");

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusApplicationApprovedEventAdapter).process(event);
    }

    @Test
    void whenConsumePreziusBusinessPartnerMatchedEvent_thenCallAdapter() {
        final PreziusBusinessPartnerMatchedEventGenerator generator = new PreziusBusinessPartnerMatchedEventGenerator();
        final PreziusBusinessPartnerMatchedEvent event = generator.generate("12345", List.of(UUID.randomUUID()));

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusBusinessPartnerMatchedEventAdapter).process(event);
    }
}
