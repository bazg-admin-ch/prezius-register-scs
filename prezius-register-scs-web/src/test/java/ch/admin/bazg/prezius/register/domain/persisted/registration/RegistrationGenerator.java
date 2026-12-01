package ch.admin.bazg.prezius.register.domain.persisted.registration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.domainservice.RegistrationBusinessIdGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RegistrationGenerator {

    public static MarkRegistration generateAsMark() {
        return generateAsMark(null);
    }

    public static LicenceRegistration generateAsLicence() {
        return generateAsLicence(null);
    }

    public static MarkRegistration generateAsMark(final Function<MarkRegistration.MarkRegistrationBuilder, MarkRegistration.MarkRegistrationBuilder> decorator) {

        var markRegistration = MarkRegistration.createNew(
                MarkType.RESPONSIBILITY_MARK, 100123,
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id("BP_TEST_001")),
                "Generated remark", LocalDate.now().minusDays(15),
                "ABC", "123",
                true, UUID.randomUUID(), LocalDate.now().plusYears(10));
        if (decorator != null) {
            markRegistration = decorator.apply(markRegistration.toBuilder()).build();
            markRegistration.businessId = RegistrationBusinessIdGenerator.generate(markRegistration.getMarkType(), markRegistration.shabSequenceNumber);
        }
        return markRegistration;
    }

    public static LicenceRegistration generateAsLicence(final Function<LicenceRegistration.LicenceRegistrationBuilder, LicenceRegistration.LicenceRegistrationBuilder> decorator) {
        var licenceRegistration = LicenceRegistration.createNew(
                LicenceType.MELTERS_LICENCE, 100456,
                OnboardedBusinessPartnerGenerator.generate(bp -> bp.id("BP_TEST_001")),
                "Generated remark", LocalDate.now().minusDays(15),
                LocalDate.now(), LocalDate.now(), LocalDate.now().plusYears(5), null);
        if (decorator != null) {
            licenceRegistration = decorator.apply(licenceRegistration.toBuilder()).build();
            licenceRegistration.businessId = RegistrationBusinessIdGenerator.generate(licenceRegistration.getLicenceType(), licenceRegistration.shabSequenceNumber);
        }
        return licenceRegistration;
    }
}
