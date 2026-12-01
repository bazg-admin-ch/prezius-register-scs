package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SynchronizeLegacyDataUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
class SynchronizeLegacyDataScheduler {

    private final SynchronizeLegacyDataUseCase synchronizeLegacyDataUseCase;

    @Scheduled(cron = "${adapter.scheduled-jobs.synchronize-legacy-data-cron-expression}")
    @SchedulerLock(name = "SynchronizeLegacyDataScheduler", lockAtLeastFor = "PT10S")
    public void process() {
        synchronizeLegacyDataUseCase.process();
    }
}
