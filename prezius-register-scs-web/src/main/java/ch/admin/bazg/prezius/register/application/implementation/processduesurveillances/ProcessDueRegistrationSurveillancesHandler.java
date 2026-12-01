package ch.admin.bazg.prezius.register.application.implementation.processduesurveillances;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessDueRegistrationSurveillancesUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationSurveillanceDueEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetSurveillanceDueRegistrationsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
class ProcessDueRegistrationSurveillancesHandler implements ProcessDueRegistrationSurveillancesUseCase {

    private final GetSurveillanceDueRegistrationsPort getSurveillanceDueRegistrationsPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final SendRegistrationSurveillanceDueEventPort sendRegistrationSurveillanceDueEventPort;

    @Override
    @Transactional
    public void process() {
        final var today = LocalDate.now();

        final var dueRegistrations = getSurveillanceDueRegistrationsPort.findActiveLicenceRegistrationsDueForSurveillance(today);
        log.info("Found {} licence registrations due for surveillance", dueRegistrations.size());

        dueRegistrations.forEach(registration -> {
            registration.renewSurveillance();
            storeRegistrationPort.store(registration);

            if (registration.getBusinessPartner() != null) {
                final var businessPartnerRegistrations = getSurveillanceDueRegistrationsPort.findAllActiveByBusinessPartnerId(registration.getBusinessPartner().getBusinessPartnerId());
                sendRegistrationSurveillanceDueEventPort.sendRegistrationSurveillanceDueEvent(registration, businessPartnerRegistrations);
                log.info("Processed surveillance due registration {}", registration.getBusinessId());
            } else {
                log.warn("Skipping surveillance due event for registration {} - no business partner assigned", registration.getBusinessId());
            }
        });
    }
}
