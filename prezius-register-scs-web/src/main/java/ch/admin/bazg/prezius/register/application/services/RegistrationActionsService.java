package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.ServletSemanticAuthorization;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction.Kind.*;

/** Selects detail-view actions; mutation endpoints independently enforce authorization. */
@Component
@RequiredArgsConstructor
public class RegistrationActionsService {
    private final ServletSemanticAuthorization authorization;

    public List<RegistrationAction> determine(final Registration registration,
                                             final RegistrationActionsGuard.ActionAvailability deletion,
                                             final RegistrationActionsGuard.ActionAvailability renewal) {
        final var token = SecurityContextHolder.getContext().getAuthentication() instanceof AnonymousAuthenticationToken
                ? null : authorization.getAuthenticationToken();
        if (token == null || token.getJeapAuthenticationContext() != JeapAuthenticationContext.USER) {
            return List.of(action(EXPORT_PDF, "i18n.detailview.action.title", registration.getId()));
        }

        final List<RegistrationAction> actions = new ArrayList<>();
        final boolean employee = authorization.hasRoleForAllPartners("marklicence-registration", "update");
        final boolean owner = registration.getBusinessPartner() != null
                && authorization.getPartnersForRole("registration", "read").contains(registration.getBusinessPartner().getTechnicalId());

        if (owner && FeatureFlags.PREZIUS_3_0.isActive()) {
            actions.add(action(RETRIEVE_DOCUMENTS, "i18n.detailview.documents.deeplink", registration.getId()));
            addRenewal(actions, registration, renewal);
            addDeletion(actions, registration, deletion, false);
        }
        if (employee) {
            if (FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
                actions.add(action(MANAGE_DOCUMENTS, "i18n.detailview.action.manageDocuments", registration.getId()));
            }
            if (FeatureFlags.PREZIUS_3_0.isActive()) {
                if (registration instanceof MarkRegistration) {
                    actions.add(action(EDIT_MARK_ATTRIBUTES, "i18n.detailview.editAttributes.action", registration.getId()));
                }
                addDeletion(actions, registration, deletion, true);
            }
        }
        return List.copyOf(actions);
    }

    private void addRenewal(final List<RegistrationAction> actions, final Registration registration,
                            final RegistrationActionsGuard.ActionAvailability availability) {
        final String label = "i18n.detailview.action.renewal";
        if (availability.allowed()) {
            actions.add(new RegistrationAction(REQUEST_RENEWAL, label, registration.getId(), null, expiryWarningDays(registration)));
        } else if (availability.blockReason() == BlockReason.RENEWAL_VIA_LICENCE && availability.alternativeRegistrationId() != null) {
            actions.add(new RegistrationAction(SWITCH_TO_LICENCE, label, availability.alternativeRegistrationId(),
                    new RegistrationAction.Dialog("i18n.detailview.renewal.modal.title", "i18n.detailview.renewal.modal.infoText",
                            "i18n.detailview.renewal.modal.infoText2", "i18n.detailview.renewal.modal.switchToLicence")));
        }
    }

    private Integer expiryWarningDays(final Registration registration) {
        if (registration instanceof MarkRegistration mark && mark.getMarkType() == MarkType.RESPONSIBILITY_MARK
                && registration.getExpiresOn() != null) {
            final long days = ChronoUnit.DAYS.between(LocalDate.now(), registration.getExpiresOn());
            if (days > 0 && days <= 90) {
                return (int) days;
            }
        }
        return null;
    }

    private void addDeletion(final List<RegistrationAction> actions, final Registration registration,
                             final RegistrationActionsGuard.ActionAvailability availability, final boolean employee) {
        final String label = employee ? "i18n.detailview.action.deactivation" : "i18n.detailview.action.deletion";
        if (availability.allowed()) {
            final var kind = employee ? DEACTIVATE : REQUEST_DELETION;
            final var dialog = !employee && registration instanceof MarkRegistration mark
                    && (mark.getMarkType() == MarkType.MELTERS_MARK || mark.getMarkType() == MarkType.ASSAYERS_MARK)
                    ? deletionDialog(mark, "requestDeletion") : null;
            actions.add(new RegistrationAction(kind, label, registration.getId(), dialog));
        } else if (availability.blockReason() == BlockReason.MIN_MARKS_GUARD && availability.alternativeRegistrationId() != null
                && registration instanceof MarkRegistration mark) {
            actions.add(new RegistrationAction(SWITCH_TO_LICENCE, label, availability.alternativeRegistrationId(), deletionDialog(mark, "switchToLicence")));
        }
    }

    private RegistrationAction.Dialog deletionDialog(final MarkRegistration mark, final String behaviour) {
        final String type = switch (mark.getMarkType()) {
            case ASSAYERS_MARK -> "assayersMark";
            case INDIVIDUAL_MELTERS_MARK -> "meltersMark";
            default -> "meltersMark";
        };
        final String prefix = "i18n.detailview.deletion.modal." + behaviour;
        return new RegistrationAction.Dialog("i18n.detailview.deletion.modal.title", prefix + "." + type + ".infoText",
                prefix + "." + type + ".infoText2", prefix + ".confirm");
    }

    private RegistrationAction action(final RegistrationAction.Kind kind, final String label, final UUID target) {
        return new RegistrationAction(kind, label, target, null);
    }
}
