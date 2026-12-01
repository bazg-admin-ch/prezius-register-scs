package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SynchronizeLegacyDataUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SynchronizeLegacyDataSchedulerTest {

    @Mock
    private SynchronizeLegacyDataUseCase synchronizeLegacyDataUseCase;

    @InjectMocks
    private SynchronizeLegacyDataScheduler synchronizeLegacyDataScheduler;

    @Test
    void whenCalled_thenCallUseCase() {
        // When
        synchronizeLegacyDataScheduler.process();

        // Then
        verify(synchronizeLegacyDataUseCase).process();
    }

}