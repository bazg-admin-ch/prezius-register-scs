package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

import java.util.UUID;

public class CannotReassignBusinessPartnerException extends PreziusNotFoundException {

    private static final String MESSAGE = "For LegacyOwner with legacySequenceNumber %s, matchedBusinessPartnerId can't be reassigned from %s to %s";

    public CannotReassignBusinessPartnerException(final UUID legacySequenceNumber, final String oldMatchedBusinessPartnerId, final String newMatchedBusinessPartnerId) {
        super(MESSAGE.formatted(legacySequenceNumber, oldMatchedBusinessPartnerId, newMatchedBusinessPartnerId));
    }
}
