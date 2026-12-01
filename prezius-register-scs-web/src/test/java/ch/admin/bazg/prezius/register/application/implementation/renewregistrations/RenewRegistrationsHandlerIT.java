package ch.admin.bazg.prezius.register.application.implementation.renewregistrations;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationApplicationGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class RenewRegistrationsHandlerIT extends ITBase {

    private static final UUID APPLICATION_ID = UUID.randomUUID();

    private final RenewRegistrationsHandler handlerUnderTest;

    @MockitoBean
    private final GetRegistrationApplicationPort getRegistrationApplicationPort;
    @MockitoBean
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;
    @MockitoBean
    private final SendPublishRegistrationCommandPort sendPublishRegistrationCommandPort;
    @MockitoBean
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    @Autowired
    private final GetRegistrationPort getRegistrationPort;
    @Autowired
    private final GetRegistrationChangeLogPort getRegistrationChangeLogPort;

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK"})
    void whenStandaloneMarkIsActive_thenExtendPreviousExpiryAndCreateChangeLog(final MarkType markType) {
        final var originalExpiresOn = LocalDate.of(2080, 2, 29);
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.markType(markType).expiresOn(originalExpiresOn).businessPartner(bp)));

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(markType)
                        .subjectRegistrationId(registration.getId())));

        handlerUnderTest.renew(APPLICATION_ID);

        final var renewedRegistration = getRegistrationPort.getById(registration.getId()).orElseThrow();
        final var expectedExpiresOn = LocalDate.of(2100, 2, 28);
        assertThat(renewedRegistration.getExpiresOn()).isEqualTo(expectedExpiresOn);
        assertThat(renewedRegistration.getLastRenewalOn()).isEqualTo(LocalDate.now());
        assertThat(renewedRegistration.getDeletedOn()).isNull();

        final var changeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(registration.getId());
        assertThat(changeLogs).hasSize(1);
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.RENEWAL);
        assertThat(changeLogs.getFirst().getTrigger()).isEqualTo(RegistrationChangeTrigger.APPLICATION);
        assertThat(changeLogs.getFirst().getApplicationId()).isEqualTo(APPLICATION_ID);

        verify(sendNotificationPort).sendRegistrationRenewedNotification(
                argThat(r -> r.getId().equals(registration.getId())));
        verify(sendPublishRegistrationCommandPort).sendPublishRegistrationCommand(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeType.RENEWAL), eq(APPLICATION_ID));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(registration.getId())), eq(APPLICATION_ID));
    }

    @Test
    void whenRenewWithExistingExpirationDeletionChangeLog_thenDeletionChangeLogDeletedAndRegistrationReactivated() {
        final var originalExpiresOn = LocalDate.now().plusYears(5);
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_002")));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.expiresOn(originalExpiresOn).deletedOn(LocalDate.now()).businessPartner(bp)));

        final var expirationDeletionLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.DELETION, registration, RegistrationChangeTrigger.EXPIRATION, null);
        registrationChangeLogJpaRepository.save(expirationDeletionLog);

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(MarkType.RESPONSIBILITY_MARK)
                        .subjectRegistrationId(registration.getId())));

        handlerUnderTest.renew(APPLICATION_ID);

        final var renewedRegistration = getRegistrationPort.getById(registration.getId()).orElseThrow();
        assertThat(renewedRegistration.getDeletedOn()).isNull();

        final var changeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(registration.getId());
        assertThat(changeLogs).hasSize(1);
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.RENEWAL);
        assertThat(changeLogs.getFirst().getTrigger()).isEqualTo(RegistrationChangeTrigger.APPLICATION);

        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(registration.getId())), eq(APPLICATION_ID));
    }

    @Test
    void whenRegistrationNotFound_thenThrowException() {
        final var missingId = UUID.randomUUID();
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .subjectRegistrationId(missingId)));

        assertThatThrownBy(() -> handlerUnderTest.renew(APPLICATION_ID))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    @Test
    void whenRenewMeltersLicence_thenLicenceAndLinkedMarksAreRenewedToSameExpiresOn() {
        final var originalLicenceExpiresOn = LocalDate.now().plusYears(1);
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_003")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l
                .licenceType(LicenceType.MELTERS_LICENCE)
                .expiresOn(originalLicenceExpiresOn)
                .businessPartner(bp)));
        final var mark1 = storageHelper.store(RegistrationGenerator.generateAsMark(m -> m
                .markType(MarkType.MELTERS_MARK)
                .shabSequenceNumber(100457)
                .expiresOn(originalLicenceExpiresOn)
                .licenceRegistration(licence)
                .businessPartner(bp)));
        final var mark2 = storageHelper.store(RegistrationGenerator.generateAsMark(m -> m
                .markType(MarkType.MELTERS_MARK)
                .shabSequenceNumber(100458)
                .expiresOn(originalLicenceExpiresOn)
                .licenceRegistration(licence)
                .businessPartner(bp)));

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.MELTERS_LICENCE)
                        .subjectRegistrationId(licence.getId())));

        handlerUnderTest.renew(APPLICATION_ID);

        final var expectedExpiresOn = originalLicenceExpiresOn.plusYears(4);

        final var renewedLicence = getRegistrationPort.getById(licence.getId()).orElseThrow();
        assertThat(renewedLicence.getExpiresOn()).isEqualTo(expectedExpiresOn);
        assertThat(renewedLicence.getLastRenewalOn()).isEqualTo(LocalDate.now());

        final var renewedMark1 = getRegistrationPort.getById(mark1.getId()).orElseThrow();
        assertThat(renewedMark1.getExpiresOn()).isEqualTo(expectedExpiresOn);
        assertThat(renewedMark1.getLastRenewalOn()).isEqualTo(LocalDate.now());

        final var renewedMark2 = getRegistrationPort.getById(mark2.getId()).orElseThrow();
        assertThat(renewedMark2.getExpiresOn()).isEqualTo(expectedExpiresOn);
        assertThat(renewedMark2.getLastRenewalOn()).isEqualTo(LocalDate.now());

        final var licenceChangeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(licence.getId());
        assertThat(licenceChangeLogs).hasSize(1);
        assertThat(licenceChangeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.RENEWAL);

        verify(sendNotificationPort).sendRegistrationRenewedNotification(argThat(r -> r.getId().equals(licence.getId())));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(r -> r.getId().equals(licence.getId())), eq(APPLICATION_ID));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(r -> r.getId().equals(mark1.getId())), eq(APPLICATION_ID));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(r -> r.getId().equals(mark2.getId())), eq(APPLICATION_ID));
    }

    @Test
    void whenIndividualMeltersLicenceIsRenewed_thenLicenceAndAllLinkedMarksExpireTwentyYearsLater() {
        final var expiresOn = LocalDate.now().plusYears(1);
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_INDIVIDUAL_RENEWAL")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp)
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE).expiresOn(expiresOn)));
        final var first = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp)
                .markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence).expiresOn(expiresOn)));
        final var second = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp)
                .markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence).shabSequenceNumber(100124).expiresOn(expiresOn.minusYears(2))));
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(RegistrationApplicationGenerator.generate(b -> b
                .id(APPLICATION_ID).registrationDetailType(LicenceType.INDIVIDUAL_MELTERS_LICENCE).subjectRegistrationId(licence.getId())));

        handlerUnderTest.renew(APPLICATION_ID);

        for (final var id : java.util.List.of(licence.getId(), first.getId(), second.getId())) {
            final var renewed = getRegistrationPort.getById(id).orElseThrow();
            assertThat(renewed.getExpiresOn()).isEqualTo(expiresOn.plusYears(20));
            assertThat(renewed.getLastRenewalOn()).isEqualTo(LocalDate.now());
            verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(r -> r.getId().equals(id)), eq(APPLICATION_ID));
        }
        verify(getRegistrationApplicationPort).getById(APPLICATION_ID);
        verify(sendNotificationPort).sendRegistrationRenewedNotification(argThat(r -> r.getId().equals(licence.getId())));
    }
}
