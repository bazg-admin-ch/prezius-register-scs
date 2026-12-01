package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

public class SynchronizationRegistrationChangeLogInconsistencyException extends PreziusBusinessLogicException {

    public static final String TEMPLATE_MESSAGE = "Shab with SeqNr %s has no values for Zeichen and Bewilligung";

    public SynchronizationRegistrationChangeLogInconsistencyException(final long shabSeqNr) {
        super(TEMPLATE_MESSAGE.formatted(shabSeqNr));
    }
}
