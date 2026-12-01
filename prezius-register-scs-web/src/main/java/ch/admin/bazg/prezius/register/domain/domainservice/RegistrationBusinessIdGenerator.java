package ch.admin.bazg.prezius.register.domain.domainservice;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RegistrationBusinessIdGenerator {

    private static final String TEMPLATE = "%s%s-%06d";
    private static final String PREFIX = "PM";

    public static String generate(final RegistrationDetailType registrationDetailType, final long sequenceNumber) {
        return String.format(TEMPLATE, PREFIX, registrationDetailType.getCode(), sequenceNumber);
    }
}
