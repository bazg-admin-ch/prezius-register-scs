package ch.admin.bazg.prezius.register.application.implementation.deleteregistrations;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.DeleteRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.application.services.RegistrationDeletionGuard;
import ch.admin.bazg.prezius.register.domain.exception.LastActiveMarkOfTypeCannotBeDeletedException;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class DeleteRegistrationsHandler implements DeleteRegistrationsUseCase {

    private final GetRegistrationApplicationPort getRegistrationApplicationPort;
    private final GetRegistrationPort getRegistrationPort;
    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final StoreRegistrationChangeLogPort storeRegistrationChangeLogPort;
    private final SendNotificationPort sendNotificationPort;
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    private final SendPublishRegistrationCommandPort sendPublishRegistrationCommandPort;
    private final RegistrationDeletionGuard registrationDeletionGuard;

    @Override
    public void delete(final UUID applicationId) {
        final var application = getRegistrationApplicationPort.getById(applicationId);
        final var registration = getRegistrationPort.getById(application.subjectRegistrationId())
                .orElseThrow(() -> new RegistrationNotFoundException(application.subjectRegistrationId()));

        deleteRegistrationAndLinkedRegistrations(registration, RegistrationChangeTrigger.APPLICATION, applicationId);
    }

    @Override
    public void delete(final UUID registrationId, final RegistrationChangeTrigger trigger) {
        final var registration = getRegistrationPort.getById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(registrationId));

        if (!registrationDeletionGuard.canDelete(registration)) {
            final var markType = ((MarkRegistration) registration).getMarkType();
            throw new LastActiveMarkOfTypeCannotBeDeletedException(registrationId, markType);
        }

        deleteRegistrationAndLinkedRegistrations(registration, trigger, null);
    }

    private void deleteRegistrationAndLinkedRegistrations(final Registration registration, final RegistrationChangeTrigger trigger, final UUID applicationId) {
        final var registrationsToDelete = new LinkedHashSet<Registration>();
        registrationsToDelete.add(registration);
        registrationsToDelete.addAll(
                getMarkRegistrationPort.getAllByLicenceRegistrationId(registration.getId()));
        if (registration instanceof final LicenceRegistration licenceRegistration
                && licenceRegistration.getLicenceType() == LicenceType.ASSAYER_LICENCE) {
            registrationsToDelete.addAll(getLicenceRegistrationPort.getAllByLicenceRegistrationIdAndLicenceType(
                    registration.getId(), LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING));
        }

        registrationsToDelete.forEach(registrationToDelete -> deleteRegistration(registrationToDelete, trigger, applicationId));

        sendNotificationPort.sendRegistrationDeletedNotification(registration, trigger);
    }

    private void deleteRegistration(final Registration registration, final RegistrationChangeTrigger trigger, final UUID applicationId) {
        registration.delete();

        final var changeLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.DELETION, registration, trigger, applicationId);
        storeRegistrationChangeLogPort.store(changeLog);

        storeRegistrationPort.store(registration);

        sendRegistrationUpdatedEventPort.sendRegistrationUpdatedEvent(registration, applicationId);
        sendPublishRegistrationCommandPort.sendPublishRegistrationCommand(registration, RegistrationChangeType.DELETION, applicationId);
    }
}
