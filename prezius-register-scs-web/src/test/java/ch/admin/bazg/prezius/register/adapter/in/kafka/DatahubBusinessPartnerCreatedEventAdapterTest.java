package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SynchronizeBusinessPartnersUseCase;
import ch.admin.bazg.prezius.register.common.generators.event.DatahubBusinessPartnerCreatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class DatahubBusinessPartnerCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final DatahubBusinessPartnerCreatedEventGenerator generator = new DatahubBusinessPartnerCreatedEventGenerator();
    private final String BUSINESS_PARTNER_ID = UUID.randomUUID().toString();

    @Mock
    private SynchronizeBusinessPartnersUseCase synchronizeBusinessPartnersUseCase;

    @Test
    void whenReceiveEvent_thenCallUseCase() {
        final DatahubBusinessPartnerCreatedEventAdapter adapterUnderTest = new DatahubBusinessPartnerCreatedEventAdapter(synchronizeBusinessPartnersUseCase);
        adapterUnderTest.process(this.generator.generate(BUSINESS_PARTNER_ID));

        verify(synchronizeBusinessPartnersUseCase).synchronizeOne(BUSINESS_PARTNER_ID);
    }

}
