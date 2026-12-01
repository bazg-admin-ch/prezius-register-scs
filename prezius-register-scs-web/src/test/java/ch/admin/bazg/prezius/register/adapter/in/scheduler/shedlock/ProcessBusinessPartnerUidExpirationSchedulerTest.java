package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessBusinessPartnerUidExpirationUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProcessBusinessPartnerUidExpirationSchedulerTest {

    @Mock
    private ProcessBusinessPartnerUidExpirationUseCase processBusinessPartnerUidExpirationUseCase;

    @InjectMocks
    private ProcessBusinessPartnerUidExpirationScheduler scheduler;

    @Test
    void whenCalled_thenCallUseCase() {
        scheduler.process();

        verify(processBusinessPartnerUidExpirationUseCase).process();
    }
}
