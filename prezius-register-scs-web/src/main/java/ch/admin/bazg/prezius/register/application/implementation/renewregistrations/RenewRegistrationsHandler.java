package ch.admin.bazg.prezius.register.application.implementation.renewregistrations;

import ch.admin.bazg.prezius.register.application.RegistrationExpirationProperties;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.RenewRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.DeleteRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class RenewRegistrationsHandler implements RenewRegistrationsUseCase {

    private final GetRegistrationApplicationPort getRegistrationApplicationPort;
    private final GetRegistrationPort getRegistrationPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final StoreRegistrationChangeLogPort storeRegistrationChangeLogPort;
    private final DeleteRegistrationChangeLogPort deleteRegistrationChangeLogPort;
    private final SendNotificationPort sendNotificationPort;
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    private final SendPublishRegistrationCommandPort sendPublishRegistrationCommandPort;
    private final RegistrationExpirationProperties registrationExpirationProperties;

    @Override
    public void renew(final UUID applicationId) {
        final var application = getRegistrationApplicationPort.getById(applicationId);
        final var primaryRegistration = getRegistrationPort.getById(application.subjectRegistrationId())
                .orElseThrow(() -> new RegistrationNotFoundException(application.subjectRegistrationId()));

        final LocalDate primaryNewExpiresOn = computeNewExpiresOn(primaryRegistration);

        renewRegistration(primaryRegistration, primaryNewExpiresOn, applicationId);
        getMarkRegistrationPort.getAllByLicenceRegistrationId(primaryRegistration.getId())
                .forEach(mark -> renewRegistration(mark, primaryNewExpiresOn, applicationId));

        sendNotificationPort.sendRegistrationRenewedNotification(primaryRegistration);
    }

    private LocalDate computeNewExpiresOn(final Registration registration) {
        final long expirationYears = registrationExpirationProperties.getExpirationYearsFor(registration.getDetailType());
        return registration.getExpiresOn().plusYears(expirationYears);
    }

    private void renewRegistration(final Registration registration, final LocalDate newExpiresOn, final UUID applicationId) {
        registration.renew(newExpiresOn);

        deleteRegistrationChangeLogPort.deleteByRegistrationIdAndChangeTypeAndTrigger(
                registration.getId(), RegistrationChangeType.DELETION, RegistrationChangeTrigger.EXPIRATION);

        final var changeLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.RENEWAL, registration, RegistrationChangeTrigger.APPLICATION, applicationId);
        storeRegistrationChangeLogPort.store(changeLog);

        storeRegistrationPort.store(registration);

        sendRegistrationUpdatedEventPort.sendRegistrationUpdatedEvent(registration, applicationId);
        sendPublishRegistrationCommandPort.sendPublishRegistrationCommand(registration, RegistrationChangeType.RENEWAL, applicationId);
    }
}
