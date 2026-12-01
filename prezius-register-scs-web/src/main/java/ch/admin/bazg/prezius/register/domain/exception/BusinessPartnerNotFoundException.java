package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;

public class BusinessPartnerNotFoundException extends PreziusNotFoundException {

    private static final String MESSAGE = "BusinessPartner with id %s not found";

    public BusinessPartnerNotFoundException(final String id) {
        super(MESSAGE.formatted(id));
    }
}
