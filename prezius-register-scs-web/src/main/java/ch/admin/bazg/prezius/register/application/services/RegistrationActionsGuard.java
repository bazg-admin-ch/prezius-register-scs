package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * Determines whether a registration is currently deletable or renewable, together with the reason
 * blocking the action (if any) and an alternative registration to point to, so the UI can show/hide
 * and explain the corresponding action buttons.
 */
@Component
@RequiredArgsConstructor
public class RegistrationActionsGuard {

    private static final Set<MarkType> LICENCE_LINKED_MARK_TYPES = EnumSet.of(
            MarkType.MELTERS_MARK,
            MarkType.INDIVIDUAL_MELTERS_MARK,
            MarkType.ASSAYERS_MARK
    );

    private final RegistrationDeletionGuard registrationDeletionGuard;

    public ActionAvailability determineDeleteAvailability(final Registration registration) {
        if (!registration.isActive()) {
            return new ActionAvailability(false, BlockReason.REGISTRATION_INACTIVE, null);
        }

        if (!isDeleteAllowedType(registration.getDetailType())) {
            return new ActionAvailability(false, BlockReason.TYPE_NOT_ALLOWED, null);
        }

        if (registration instanceof final MarkRegistration markRegistration
                && LICENCE_LINKED_MARK_TYPES.contains(markRegistration.getMarkType())
                && !registrationDeletionGuard.canDelete(registration)) {
            return new ActionAvailability(false, BlockReason.MIN_MARKS_GUARD, alternativeLicenceRegistrationId(markRegistration));
        }

        return new ActionAvailability(true, null, null);
    }

    public ActionAvailability determineRenewAvailability(final Registration registration) {
        if (!registration.isActive()) {
            return new ActionAvailability(false, BlockReason.REGISTRATION_INACTIVE, null);
        }

        if (registration instanceof final MarkRegistration markRegistration && LICENCE_LINKED_MARK_TYPES.contains(markRegistration.getMarkType())) {
            return new ActionAvailability(false, BlockReason.RENEWAL_VIA_LICENCE, alternativeLicenceRegistrationId(markRegistration));
        }

        if (!isRenewAllowedType(registration.getDetailType())) {
            return new ActionAvailability(false, BlockReason.TYPE_NOT_ALLOWED, null);
        }

        return new ActionAvailability(true, null, null);
    }

    private static UUID alternativeLicenceRegistrationId(final MarkRegistration markRegistration) {
        return markRegistration.getLicenceRegistration() == null ? null : markRegistration.getLicenceRegistration().getId();
    }

    private static boolean isDeleteAllowedType(final RegistrationDetailType type) {
        return type == MarkType.RESPONSIBILITY_MARK
                || type == MarkType.COLLECTIVE_RESPONSIBILITY_MARK
                || type == MarkType.INDIVIDUAL_MELTERS_MARK
                || type == MarkType.MELTERS_MARK
                || type == MarkType.ASSAYERS_MARK
                || type == LicenceType.MELTERS_LICENCE
                || type == LicenceType.INDIVIDUAL_MELTERS_LICENCE
                || type == LicenceType.ASSAYER_LICENCE
                || type == LicenceType.PURCHASE_LICENCE
                || type == LicenceType.PURCHASE_REGISTRATION
                || type == LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING;
    }

    private static boolean isRenewAllowedType(final RegistrationDetailType type) {
        return type == MarkType.RESPONSIBILITY_MARK
                || type == MarkType.COLLECTIVE_RESPONSIBILITY_MARK
                || type == LicenceType.MELTERS_LICENCE
                || type == LicenceType.INDIVIDUAL_MELTERS_LICENCE
                || type == LicenceType.PURCHASE_LICENCE;
    }

    public record ActionAvailability(boolean allowed, BlockReason blockReason, UUID alternativeRegistrationId) {
    }
}
