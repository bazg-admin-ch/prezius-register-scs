package ch.admin.bazg.prezius.register.domain.exception;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;

public class LicenceTypeDoesNotExistInLegacyDataException extends PreziusBusinessLogicException {
    public static final String TEMPLATE_MESSAGE = "LicenceType %s does not exist as legacy data";

    public LicenceTypeDoesNotExistInLegacyDataException(final LicenceType licenceType) {
        super(TEMPLATE_MESSAGE.formatted(licenceType));
    }
}
