package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.NotifyAboutUpcomingExpirationUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
class NotifyUpcomingExpirationScheduler {

    private final NotifyAboutUpcomingExpirationUseCase notifyAboutUpcomingExpirationUseCase;

    @Scheduled(cron = "${adapter.scheduled-jobs.notify-upcoming-expiration-cron-expression}")
    @SchedulerLock(name = "NotifyUpcomingExpirationScheduler", lockAtLeastFor = "PT10S")
    public void process() {
        notifyAboutUpcomingExpirationUseCase.process();
    }
}
