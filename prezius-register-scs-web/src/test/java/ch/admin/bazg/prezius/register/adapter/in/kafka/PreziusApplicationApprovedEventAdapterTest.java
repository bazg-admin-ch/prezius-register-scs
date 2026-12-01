package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.event.application.ApplicationType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.DeleteRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.RenewRegistrationsUseCase;
import ch.admin.bazg.prezius.register.common.generators.event.PreziusApplicationApprovedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PreziusApplicationApprovedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private static final UUID APPLICATION_ID = UUID.randomUUID();

    private final PreziusApplicationApprovedEventGenerator generator = new PreziusApplicationApprovedEventGenerator();

    @Mock
    private CreateRegistrationUseCase createRegistrationUseCase;
    @Mock
    private RenewRegistrationsUseCase renewRegistrationsUseCase;
    @Mock
    private DeleteRegistrationsUseCase deleteRegistrationsUseCase;
    @InjectMocks
    private PreziusApplicationApprovedEventAdapter adapterUnderTest;

    @Test
    void whenReceiveEventWithApplicationTypeNewRegistration_thenCallCreateUseCase() {
        adapterUnderTest.process(generator.generate(APPLICATION_ID.toString(), ApplicationType.NEW_REGISTRATION));

        verify(createRegistrationUseCase).create(APPLICATION_ID);
        verifyNoInteractions(renewRegistrationsUseCase, deleteRegistrationsUseCase);
    }

    @Test
    void whenReceiveEventWithApplicationTypeRenewal_thenCallRenewUseCase() {
        adapterUnderTest.process(generator.generate(APPLICATION_ID.toString(), ApplicationType.RENEWAL));

        verify(renewRegistrationsUseCase).renew(APPLICATION_ID);
        verifyNoInteractions(createRegistrationUseCase, deleteRegistrationsUseCase);
    }

    @Test
    void whenReceiveEventWithApplicationTypeDeletion_thenCallDeleteUseCase() {
        adapterUnderTest.process(generator.generate(APPLICATION_ID.toString(), ApplicationType.DELETION));

        verify(deleteRegistrationsUseCase).delete(APPLICATION_ID);
        verifyNoInteractions(createRegistrationUseCase, renewRegistrationsUseCase);
    }

    @Test
    void whenReceiveEventWithApplicationTypeNull_thenDefaultToCreateUseCase() {
        adapterUnderTest.process(generator.generate(APPLICATION_ID.toString(), null));

        verify(createRegistrationUseCase).create(APPLICATION_ID);
        verifyNoInteractions(renewRegistrationsUseCase, deleteRegistrationsUseCase);
    }
}
