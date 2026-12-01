package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RegistrationActionsGuardTest {
    private final RegistrationDeletionGuard deletionGuard = mock(RegistrationDeletionGuard.class);
    private final RegistrationActionsGuard guardUnderTest = new RegistrationActionsGuard(deletionGuard);

    @ParameterizedTest
    @EnumSource(LicenceType.class)
    void determineDeleteAvailability_whenLicenceIsActive_thenDeletionIsAllowed(final LicenceType type) {
        final var registration = RegistrationGenerator.generateAsLicence(builder -> builder.licenceType(type));

        final var result = guardUnderTest.determineDeleteAvailability(registration);

        assertThat(result).isEqualTo(new RegistrationActionsGuard.ActionAvailability(true, null, null));
    }

    @ParameterizedTest
    @CsvSource({"MELTERS_LICENCE,true", "INDIVIDUAL_MELTERS_LICENCE,true", "PURCHASE_LICENCE,true",
            "ASSAYER_LICENCE,false", "PURCHASE_REGISTRATION,false", "ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING,false"})
    void determineRenewAvailability_whenLicenceIsActive_thenApplyItsRenewalRule(final LicenceType type, final boolean renewable) {
        final var registration = RegistrationGenerator.generateAsLicence(builder -> builder.licenceType(type));

        final var result = guardUnderTest.determineRenewAvailability(registration);

        assertThat(result).isEqualTo(new RegistrationActionsGuard.ActionAvailability(renewable, renewable ? null : BlockReason.TYPE_NOT_ALLOWED, null));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK"})
    void determineDeleteAvailability_whenStandaloneMarkIsActive_thenDeletionIsAllowed(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type));

        assertThat(guardUnderTest.determineDeleteAvailability(registration))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(true, null, null));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK"})
    void determineRenewAvailability_whenStandaloneMarkIsActive_thenRenewalIsAllowed(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type));

        assertThat(guardUnderTest.determineRenewAvailability(registration))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(true, null, null));
    }

    @ParameterizedTest
    @CsvSource({"MELTERS_MARK,true", "MELTERS_MARK,false", "INDIVIDUAL_MELTERS_MARK,true",
            "INDIVIDUAL_MELTERS_MARK,false", "ASSAYERS_MARK,true", "ASSAYERS_MARK,false"})
    void determineDeleteAvailability_whenMarkIsLicenceLinked_thenRespectMinimumActiveMarks(final MarkType type, final boolean deletable) {
        final UUID licenceId = UUID.randomUUID();
        final var licence = mock(LicenceRegistration.class);
        when(licence.getId()).thenReturn(licenceId);
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type).licenceRegistration(licence));
        when(deletionGuard.canDelete(registration)).thenReturn(deletable);

        final var result = guardUnderTest.determineDeleteAvailability(registration);

        assertThat(result).isEqualTo(new RegistrationActionsGuard.ActionAvailability(deletable,
                deletable ? null : BlockReason.MIN_MARKS_GUARD, deletable ? null : licenceId));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"MELTERS_MARK", "INDIVIDUAL_MELTERS_MARK", "ASSAYERS_MARK"})
    void determineRenewAvailability_whenMarkIsLicenceLinked_thenRenewViaLicence(final MarkType type) {
        final UUID licenceId = UUID.randomUUID();
        final var licence = mock(LicenceRegistration.class);
        when(licence.getId()).thenReturn(licenceId);
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type).licenceRegistration(licence));

        assertThat(guardUnderTest.determineRenewAvailability(registration))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(false, BlockReason.RENEWAL_VIA_LICENCE, licenceId));
    }

    @ParameterizedTest
    @EnumSource(MarkType.class)
    void determineDeleteAvailability_whenMarkIsInactive_thenInactiveTakesPrecedence(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type).deletedOn(LocalDate.now()));

        assertThat(guardUnderTest.determineDeleteAvailability(registration))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(false, BlockReason.REGISTRATION_INACTIVE, null));
    }

    @ParameterizedTest
    @EnumSource(MarkType.class)
    void determineRenewAvailability_whenMarkIsInactive_thenInactiveTakesPrecedence(final MarkType type) {
        final var registration = RegistrationGenerator.generateAsMark(builder -> builder.markType(type).deletedOn(LocalDate.now()));

        assertThat(guardUnderTest.determineRenewAvailability(registration))
                .isEqualTo(new RegistrationActionsGuard.ActionAvailability(false, BlockReason.REGISTRATION_INACTIVE, null));
    }

    @ParameterizedTest
    @EnumSource(LicenceType.class)
    void determineDeleteAvailability_whenLicenceIsInactive_thenInactiveTakesPrecedence(final LicenceType type) {
        final var registration = RegistrationGenerator.generateAsLicence(builder -> builder.licenceType(type).deletedOn(LocalDate.now()));

        assertThat(guardUnderTest.determineDeleteAvailability(registration).blockReason()).isEqualTo(BlockReason.REGISTRATION_INACTIVE);
    }

    @ParameterizedTest
    @EnumSource(LicenceType.class)
    void determineRenewAvailability_whenLicenceIsInactive_thenInactiveTakesPrecedence(final LicenceType type) {
        final var registration = RegistrationGenerator.generateAsLicence(builder -> builder.licenceType(type).deletedOn(LocalDate.now()));

        assertThat(guardUnderTest.determineRenewAvailability(registration).blockReason()).isEqualTo(BlockReason.REGISTRATION_INACTIVE);
    }
}
