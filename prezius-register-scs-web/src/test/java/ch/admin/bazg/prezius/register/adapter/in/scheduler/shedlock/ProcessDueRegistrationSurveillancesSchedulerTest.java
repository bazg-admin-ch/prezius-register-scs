package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessDueRegistrationSurveillancesUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProcessDueRegistrationSurveillancesSchedulerTest {

    @Mock
    private ProcessDueRegistrationSurveillancesUseCase processDueRegistrationSurveillancesUseCase;

    @InjectMocks
    private ProcessDueRegistrationSurveillancesScheduler scheduler;

    @Test
    void whenCalled_thenCallUseCase() {
        scheduler.process();

        verify(processDueRegistrationSurveillancesUseCase).process();
    }
}
