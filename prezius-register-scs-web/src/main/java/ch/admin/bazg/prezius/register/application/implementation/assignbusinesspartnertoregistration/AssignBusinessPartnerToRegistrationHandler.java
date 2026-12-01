package ch.admin.bazg.prezius.register.application.implementation.assignbusinesspartnertoregistration;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.AssignBusinessPartnerToRegistrationUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetOnboardedBusinessPartnerPort;
import ch.admin.bazg.prezius.register.domain.exception.BusinessPartnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.exception.CannotReassignBusinessPartnerException;
import ch.admin.bazg.prezius.register.domain.exception.LegacyOwnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class AssignBusinessPartnerToRegistrationHandler implements AssignBusinessPartnerToRegistrationUseCase {

    private final GetOnboardedBusinessPartnerPort getOnboardedBusinessPartnerPort;
    private final GetLegacyOwnerPort getLegacyOwnerPort;
    private final SendNotificationPort sendNotificationPort;
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;

    @Override
    public void assign(final String businessPartnerId, final List<UUID> legacyOwnerIds) {
        final var businessPartner = getOnboardedBusinessPartnerPort.getById(businessPartnerId)
                                                                   .orElseThrow(() -> new BusinessPartnerNotFoundException(businessPartnerId));

        legacyOwnerIds.forEach(legacyOwnerId -> this.maybeAssignBusinessPartnerToSingleLegacyOwner(legacyOwnerId, businessPartner));
    }

    private void maybeAssignBusinessPartnerToSingleLegacyOwner(final UUID legacyOwnerId, final OnboardedBusinessPartner businessPartner) {
        final var legacyOwner = getLegacyOwnerPort.getById(legacyOwnerId).orElseThrow(() -> new LegacyOwnerNotFoundException(legacyOwnerId));

        if (legacyOwner.getMatchedBusinessPartner() != null && !legacyOwner.getMatchedBusinessPartner().getId().equals(businessPartner.getId())) {
            throw new CannotReassignBusinessPartnerException(legacyOwnerId, legacyOwner.getMatchedBusinessPartner().getId(), businessPartner.getId());
        }
        if (legacyOwner.getMatchedBusinessPartner() == null) {
            assignBusinessPartnerToSingleLegacyOwner(legacyOwner, businessPartner);
        }
    }

    private void assignBusinessPartnerToSingleLegacyOwner(final LegacyOwner legacyOwner, final OnboardedBusinessPartner businessPartner) {
        legacyOwner.getRegistrations().forEach(registration -> this.assignBusinessPartnerToSingleRegistration(registration, businessPartner));
        legacyOwner.updateMatchedBusinessPartner(businessPartner);
        sendNotificationPort.sendMarksAuthorizationsTransferredNotification(businessPartner.getId());
    }

    private void assignBusinessPartnerToSingleRegistration(final Registration registration, final OnboardedBusinessPartner businessPartner) {
        registration.updateBusinessPartner(businessPartner);
        sendRegistrationUpdatedEventPort.sendRegistrationUpdatedEvent(registration);
    }
}
