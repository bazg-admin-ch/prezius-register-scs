package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

import java.util.Map;

public class SynchronizationInconsistencyException extends PreziusBusinessLogicException {

    public static final String TEMPLATE_MESSAGE = "%s with %s could not be found when saving %s";

    public SynchronizationInconsistencyException(final String notFoundEntityType, final Map<String, Object> identities, final String entityToSynchronize) {
        super(TEMPLATE_MESSAGE.formatted(notFoundEntityType, identities.toString(), entityToSynchronize));
    }
}
