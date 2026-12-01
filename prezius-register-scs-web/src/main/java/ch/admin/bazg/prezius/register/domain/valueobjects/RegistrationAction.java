package ch.admin.bazg.prezius.register.domain.valueobjects;

import java.util.UUID;

public record RegistrationAction(Kind kind, String labelKey, UUID targetRegistrationId, Dialog dialog, Integer expiryWarningDays) {
    public RegistrationAction(final Kind kind, final String labelKey, final UUID targetRegistrationId, final Dialog dialog) {
        this(kind, labelKey, targetRegistrationId, dialog, null);
    }
    public enum Kind {
        EXPORT_PDF, RETRIEVE_DOCUMENTS, MANAGE_DOCUMENTS, EDIT_MARK_ATTRIBUTES,
        REQUEST_RENEWAL, REQUEST_DELETION, DEACTIVATE, SWITCH_TO_LICENCE
    }

    public record Dialog(String titleKey, String textKey, String secondTextKey, String confirmLabelKey) {}
}
