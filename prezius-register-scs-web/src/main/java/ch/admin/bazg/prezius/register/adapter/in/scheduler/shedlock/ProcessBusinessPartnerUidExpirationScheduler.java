package ch.admin.bazg.prezius.register.adapter.in.scheduler.shedlock;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessBusinessPartnerUidExpirationUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
class ProcessBusinessPartnerUidExpirationScheduler {

    private final ProcessBusinessPartnerUidExpirationUseCase processBusinessPartnerUidExpirationUseCase;

    @Scheduled(cron = "${adapter.scheduled-jobs.process-business-partner-uid-expiration-cron-expression}")
    @SchedulerLock(name = "ProcessBusinessPartnerUidExpirationScheduler", lockAtLeastFor = "PT10S")
    public void process() {
        processBusinessPartnerUidExpirationUseCase.process();
    }
}
