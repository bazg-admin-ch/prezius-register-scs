package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

/**
 * Determines whether a registration is currently deletable. Reusable independently of the
 * delete use case, e.g. to check deletability before offering a deletion action.
 */
@Component
@RequiredArgsConstructor
public class RegistrationDeletionGuard {

    private static final Set<MarkType> LICENCE_LINKED_MARK_TYPES = EnumSet.of(
            MarkType.MELTERS_MARK,
            MarkType.INDIVIDUAL_MELTERS_MARK,
            MarkType.ASSAYERS_MARK
    );

    private final GetMarkRegistrationPort getMarkRegistrationPort;

    public boolean canDelete(final Registration registration) {
        if (!(registration instanceof final MarkRegistration markRegistration)) {
            return true;
        }

        final var markType = markRegistration.getMarkType();
        if (!LICENCE_LINKED_MARK_TYPES.contains(markType)) {
            return true;
        }

        final var businessPartner = markRegistration.getBusinessPartner();
        if (businessPartner == null) {
            return true;
        }

        final long activeMarksOfTypeCount = getMarkRegistrationPort
                .getAllByBusinessPartnerIdAndMarkType(businessPartner.getId(), markType)
                .stream()
                .filter(Registration::isActive)
                .count();

        return activeMarksOfTypeCount > 1;
    }
}
