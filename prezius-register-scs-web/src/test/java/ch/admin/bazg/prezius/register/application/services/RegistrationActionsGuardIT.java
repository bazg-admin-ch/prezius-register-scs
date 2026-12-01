package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RegistrationActionsGuardIT extends ITBase {
    private final RegistrationActionsGuard guardUnderTest;

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"MELTERS_MARK", "INDIVIDUAL_MELTERS_MARK", "ASSAYERS_MARK"})
    void determineDeleteAvailability_whenOnlyOneActiveMarkRemains_thenReturnMinimumGuardAndLicence(final MarkType type) {
        final var partner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(partner).licenceType(linkedLicenceType(type))));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).markType(type).licenceRegistration(licence)));
        storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).markType(type)
                .licenceRegistration(licence).shabSequenceNumber(100124).deletedOn(LocalDate.now())));

        assertThat(guardUnderTest.determineDeleteAvailability(mark))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(false, BlockReason.MIN_MARKS_GUARD, licence.getId()));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"MELTERS_MARK", "INDIVIDUAL_MELTERS_MARK", "ASSAYERS_MARK"})
    void determineDeleteAvailability_whenPartnerHasAnotherActiveMarkOnDifferentLicence_thenAllowDeletion(final MarkType type) {
        final var partner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(partner).licenceType(linkedLicenceType(type))));
        final var otherLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(partner)
                .licenceType(linkedLicenceType(type)).shabSequenceNumber(100457)));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).markType(type).licenceRegistration(licence)));
        storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).markType(type).licenceRegistration(otherLicence).shabSequenceNumber(100124)));

        assertThat(guardUnderTest.determineDeleteAvailability(mark))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(true, null, null));
    }

    @ParameterizedTest
    @CsvSource({"MELTERS_MARK,MELTERS_LICENCE", "INDIVIDUAL_MELTERS_MARK,INDIVIDUAL_MELTERS_LICENCE", "ASSAYERS_MARK,ASSAYER_LICENCE"})
    void determineRenewAvailability_whenLinkedMarkIsLoadedFromPersistence_thenReturnItsLicence(final MarkType type, final LicenceType licenceType) {
        final var partner = storageHelper.store(OnboardedBusinessPartnerGenerator.generate());
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(partner).licenceType(licenceType)));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(partner).markType(type).licenceRegistration(licence)));

        assertThat(guardUnderTest.determineRenewAvailability(mark))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(false, BlockReason.RENEWAL_VIA_LICENCE, licence.getId()));
    }

    private LicenceType linkedLicenceType(final MarkType type) {
        return switch (type) {
            case INDIVIDUAL_MELTERS_MARK -> LicenceType.INDIVIDUAL_MELTERS_LICENCE;
            case ASSAYERS_MARK -> LicenceType.ASSAYER_LICENCE;
            default -> LicenceType.MELTERS_LICENCE;
        };
    }
}
