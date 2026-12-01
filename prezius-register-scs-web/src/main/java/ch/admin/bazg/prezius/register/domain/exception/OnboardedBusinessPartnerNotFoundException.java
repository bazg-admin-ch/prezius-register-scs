package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

public class OnboardedBusinessPartnerNotFoundException extends PreziusNotFoundException {

    private static final String MESSAGE = "OnboardedBusinessPartner with id %s not found";

    public OnboardedBusinessPartnerNotFoundException(final String id) {
        super(MESSAGE.formatted(id));
    }
}
