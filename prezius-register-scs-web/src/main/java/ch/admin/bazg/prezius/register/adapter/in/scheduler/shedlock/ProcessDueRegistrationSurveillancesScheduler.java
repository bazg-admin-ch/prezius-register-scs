package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessDueRegistrationSurveillancesUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
class ProcessDueRegistrationSurveillancesScheduler {

    private final ProcessDueRegistrationSurveillancesUseCase processDueRegistrationSurveillancesUseCase;

    @Scheduled(cron = "${adapter.scheduled-jobs.process-due-registration-surveillances-cron-expression}")
    @SchedulerLock(name = "ProcessDueRegistrationSurveillancesScheduler", lockAtLeastFor = "PT10S")
    public void process() {
        processDueRegistrationSurveillancesUseCase.process();
    }
}
