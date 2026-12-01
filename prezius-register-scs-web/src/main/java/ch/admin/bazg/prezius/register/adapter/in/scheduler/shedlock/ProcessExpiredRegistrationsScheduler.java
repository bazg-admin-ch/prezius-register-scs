package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessExpiredRegistrationsUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
class ProcessExpiredRegistrationsScheduler {

    private final ProcessExpiredRegistrationsUseCase processExpiredRegistrationsUseCase;

    @Scheduled(cron = "${adapter.scheduled-jobs.process-expired-registrations-cron-expression}")
    @SchedulerLock(name = "ProcessExpiredRegistrationsScheduler", lockAtLeastFor = "PT10S")
    public void process() {
        processExpiredRegistrationsUseCase.process();
    }
}
