package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.AssignBusinessPartnerToRegistrationUseCase;
import ch.admin.bazg.prezius.register.common.generators.event.PreziusBusinessPartnerMatchedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBusinessPartnerMatchedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final PreziusBusinessPartnerMatchedEventGenerator generator = new PreziusBusinessPartnerMatchedEventGenerator();
    private static final String BUSINESS_PARTNER_ID = UUID.randomUUID().toString();
    private static final UUID LEGACY_OWNER_ID = UUID.randomUUID();

    @Mock
    private AssignBusinessPartnerToRegistrationUseCase assignBusinessPartnerToRegistrationUseCase;

    @Test
    void whenReceiveEvent_thenCallUseCase() {
        final PreziusBusinessPartnerMatchedEventAdapter adapterUnderTest = new PreziusBusinessPartnerMatchedEventAdapter(assignBusinessPartnerToRegistrationUseCase);
        adapterUnderTest.process(generator.generate(BUSINESS_PARTNER_ID, List.of(LEGACY_OWNER_ID)));

        verify(assignBusinessPartnerToRegistrationUseCase).assign(BUSINESS_PARTNER_ID, List.of(LEGACY_OWNER_ID));
    }
}
