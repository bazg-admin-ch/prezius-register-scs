package ch.admin.bazg.prezius.register.application.implementation.deleteregistrations;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.LastActiveMarkOfTypeCannotBeDeletedException;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationApplicationGenerator;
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

import java.util.UUID;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class DeleteRegistrationsHandlerIT extends ITBase {

    private static final UUID APPLICATION_ID = UUID.randomUUID();

    private final DeleteRegistrationsHandler handlerUnderTest;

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
    void delete_whenStandaloneMarkIsActive_thenDeactivateRegistrationAndCreateChangeLog(final MarkType markType) {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_001")));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.markType(markType).businessPartner(bp)));

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(markType)
                        .subjectRegistrationId(registration.getId())));

        handlerUnderTest.delete(APPLICATION_ID);

        final var deletedRegistration = getRegistrationPort.getById(registration.getId()).orElseThrow();
        assertThat(deletedRegistration.getDeletedOn()).isNotNull();
        assertThat(deletedRegistration.isActive()).isFalse();

        final var changeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(registration.getId());
        assertThat(changeLogs).hasSize(1);
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.DELETION);
        assertThat(changeLogs.getFirst().getTrigger()).isEqualTo(RegistrationChangeTrigger.APPLICATION);
        assertThat(changeLogs.getFirst().getApplicationId()).isEqualTo(APPLICATION_ID);

        verify(sendNotificationPort).sendRegistrationDeletedNotification(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeTrigger.APPLICATION));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(registration.getId())), eq(APPLICATION_ID));
        verify(sendPublishRegistrationCommandPort).sendPublishRegistrationCommand(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeType.DELETION), eq(APPLICATION_ID));
    }

    @Test
    void delete_whenApplicationHasLinkedMarks_thenAllRegistrationsAreDeactivated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_002")));
        final var primaryLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp)));
        final var linkedMark = storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.businessPartner(bp).licenceRegistration(primaryLicence)));

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .subjectRegistrationId(primaryLicence.getId())));

        handlerUnderTest.delete(APPLICATION_ID);

        final var deletedPrimary = getRegistrationPort.getById(primaryLicence.getId()).orElseThrow();
        assertThat(deletedPrimary.getDeletedOn()).isNotNull();

        final var deletedLinked = getRegistrationPort.getById(linkedMark.getId()).orElseThrow();
        assertThat(deletedLinked.getDeletedOn()).isNotNull();

        verify(sendNotificationPort).sendRegistrationDeletedNotification(
                argThat(r -> r.getId().equals(primaryLicence.getId())), eq(RegistrationChangeTrigger.APPLICATION));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(primaryLicence.getId())), eq(APPLICATION_ID));
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(linkedMark.getId())), eq(APPLICATION_ID));
    }

    @Test
    void delete_whenAssayerLicenceApplicationHasLinkedRegistrations_thenOnlyAllowedLinkedRegistrationsAreDeactivated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_006")));
        final var primaryLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ASSAYER_LICENCE)));
        final var linkedMark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.ASSAYERS_MARK)
                .licenceRegistration(primaryLicence)));
        final var linkedAdditionalLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                .licenceRegistration(primaryLicence)));
        final var unrelatedLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.PURCHASE_LICENCE)
                .licenceRegistration(primaryLicence)));

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ASSAYER_LICENCE)
                        .subjectRegistrationId(primaryLicence.getId())));

        handlerUnderTest.delete(APPLICATION_ID);

        assertThat(getRegistrationPort.getById(primaryLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
        assertThat(getRegistrationPort.getById(linkedMark.getId()).orElseThrow().getDeletedOn()).isNotNull();
        assertThat(getRegistrationPort.getById(linkedAdditionalLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
        assertThat(getRegistrationPort.getById(unrelatedLicence.getId()).orElseThrow().getDeletedOn()).isNull();
        assertThat(getRegistrationChangeLogPort.getAllByRegistrationId(linkedAdditionalLicence.getId())).hasSize(1);

        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(linkedAdditionalLicence.getId())), eq(APPLICATION_ID));
    }

    @Test
    void delete_whenAssayerLicenceApplicationHasNoLinkedAdditionalLicence_thenLicenceIsDeactivated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_009")));
        final var primaryLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ASSAYER_LICENCE)));

        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ASSAYER_LICENCE)
                        .subjectRegistrationId(primaryLicence.getId())));

        handlerUnderTest.delete(APPLICATION_ID);

        assertThat(getRegistrationPort.getById(primaryLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
    }

    @Test
    void delete_whenApplicationRegistrationIsNotFound_thenThrowException() {
        final var missingId = UUID.randomUUID();
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .subjectRegistrationId(missingId)));

        assertThatThrownBy(() -> handlerUnderTest.delete(APPLICATION_ID))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    @Test
    void delete_whenEmployeeDeactivatesRegistration_thenRegistrationIsDeactivatedAndChangeLogCreated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_003")));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.RESPONSIBILITY_MARK)));

        handlerUnderTest.delete(registration.getId(), RegistrationChangeTrigger.EMPLOYEE_ACTION);

        final var deletedRegistration = getRegistrationPort.getById(registration.getId()).orElseThrow();
        assertThat(deletedRegistration.getDeletedOn()).isNotNull();

        final var changeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(registration.getId());
        assertThat(changeLogs).hasSize(1);
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.DELETION);
        assertThat(changeLogs.getFirst().getTrigger()).isEqualTo(RegistrationChangeTrigger.EMPLOYEE_ACTION);
        assertThat(changeLogs.getFirst().getApplicationId()).isNull();

        verify(sendNotificationPort).sendRegistrationDeletedNotification(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeTrigger.EMPLOYEE_ACTION));
    }

    @ParameterizedTest
    @EnumSource(value = RegistrationChangeTrigger.class, names = {"EMPLOYEE_ACTION", "EXPIRATION", "BP_UID_EXPIRATION"})
    void delete_whenTriggeredWithoutApplication_thenPublishCommandIsSentWithoutApplicationId(final RegistrationChangeTrigger trigger) {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_PUBLISH")));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.RESPONSIBILITY_MARK)));

        handlerUnderTest.delete(registration.getId(), trigger);

        verify(sendPublishRegistrationCommandPort).sendPublishRegistrationCommand(
                argThat(r -> r.getId().equals(registration.getId())), eq(RegistrationChangeType.DELETION), isNull());
    }

    @Test
    void delete_whenEmployeeDeactivatesLicenceWithLinkedMarks_thenAllRegistrationsAreDeactivated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_004")));
        final var primaryLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp)));
        final var linkedMark = storageHelper.store(RegistrationGenerator.generateAsMark(b ->
                b.businessPartner(bp).licenceRegistration(primaryLicence)));

        handlerUnderTest.delete(primaryLicence.getId(), RegistrationChangeTrigger.EMPLOYEE_ACTION);

        final var deletedPrimary = getRegistrationPort.getById(primaryLicence.getId()).orElseThrow();
        assertThat(deletedPrimary.getDeletedOn()).isNotNull();

        final var deletedLinked = getRegistrationPort.getById(linkedMark.getId()).orElseThrow();
        assertThat(deletedLinked.getDeletedOn()).isNotNull();
    }

    @Test
    void delete_whenEmployeeDeactivatesAssayerLicence_thenLinkedAdditionalLicenceIsDeactivated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_007")));
        final var primaryLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ASSAYER_LICENCE)));
        final var linkedAdditionalLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                .licenceRegistration(primaryLicence)));

        handlerUnderTest.delete(primaryLicence.getId(), RegistrationChangeTrigger.EMPLOYEE_ACTION);

        assertThat(getRegistrationPort.getById(primaryLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
        assertThat(getRegistrationPort.getById(linkedAdditionalLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
        verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(
                argThat(argument -> argument.getId().equals(linkedAdditionalLicence.getId())), isNull());
    }

    @Test
    void delete_whenEmployeeDeactivatesAssayerLicenceWithoutAdditionalLicence_thenLicenceIsDeactivated() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_010")));
        final var primaryLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ASSAYER_LICENCE)));

        handlerUnderTest.delete(primaryLicence.getId(), RegistrationChangeTrigger.EMPLOYEE_ACTION);

        assertThat(getRegistrationPort.getById(primaryLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
    }

    @Test
    void delete_whenEmployeeDeactivatesAdditionalLicence_thenParentAssayerLicenceRemainsActive() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_008")));
        final var parentLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ASSAYER_LICENCE)));
        final var additionalLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b
                .businessPartner(bp)
                .licenceType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                .licenceRegistration(parentLicence)));

        handlerUnderTest.delete(additionalLicence.getId(), RegistrationChangeTrigger.EMPLOYEE_ACTION);

        assertThat(getRegistrationPort.getById(additionalLicence.getId()).orElseThrow().getDeletedOn()).isNotNull();
        assertThat(getRegistrationPort.getById(parentLicence.getId()).orElseThrow().getDeletedOn()).isNull();
    }

    @Test
    void delete_whenEmployeeRegistrationIsNotFound_thenThrowException() {
        final var missingId = UUID.randomUUID();

        assertThatThrownBy(() -> handlerUnderTest.delete(missingId, RegistrationChangeTrigger.EMPLOYEE_ACTION))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    @Test
    void delete_whenIndividualMeltersLicenceDeletionIsApproved_thenAllLinkedMarksAreInactive() {
        final var fixture = storeIndividualLicenceAndMarks();
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(RegistrationApplicationGenerator.generate(b -> b
                .id(APPLICATION_ID).registrationDetailType(LicenceType.INDIVIDUAL_MELTERS_LICENCE).subjectRegistrationId(fixture.licenceId())));

        handlerUnderTest.delete(APPLICATION_ID);

        assertDeactivated(fixture, RegistrationChangeTrigger.APPLICATION, APPLICATION_ID);
        verify(getRegistrationApplicationPort).getById(APPLICATION_ID);
    }

    @Test
    void delete_whenEmployeeDeactivatesIndividualMeltersLicence_thenAllLinkedMarksAreInactive() {
        final var fixture = storeIndividualLicenceAndMarks();

        handlerUnderTest.delete(fixture.licenceId(), RegistrationChangeTrigger.EMPLOYEE_ACTION);

        assertDeactivated(fixture, RegistrationChangeTrigger.EMPLOYEE_ACTION, null);
    }

    private IndividualLicenceFixture storeIndividualLicenceAndMarks() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_INDIVIDUAL_DELETE")));
        final var licence = storageHelper.store(RegistrationGenerator.generateAsLicence(b -> b.businessPartner(bp)
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)));
        final var first = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp)
                .markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence)));
        final var second = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.businessPartner(bp)
                .markType(MarkType.INDIVIDUAL_MELTERS_MARK).licenceRegistration(licence).shabSequenceNumber(100124)));
        return new IndividualLicenceFixture(licence.getId(), List.of(licence.getId(), first.getId(), second.getId()));
    }

    private void assertDeactivated(final IndividualLicenceFixture fixture, final RegistrationChangeTrigger trigger, final UUID applicationId) {
        for (final var id : fixture.registrationIds()) {
            assertThat(getRegistrationPort.getById(id).orElseThrow().isActive()).isFalse();
            assertThat(getRegistrationChangeLogPort.getAllByRegistrationId(id)).singleElement().satisfies(log -> {
                assertThat(log.getTrigger()).isEqualTo(trigger);
                assertThat(log.getApplicationId()).isEqualTo(applicationId);
            });
            verify(sendRegistrationUpdatedEventPort).sendRegistrationUpdatedEvent(argThat(r -> r.getId().equals(id)), eq(applicationId));
        }
        verify(sendNotificationPort).sendRegistrationDeletedNotification(argThat(r -> r.getId().equals(fixture.licenceId())), eq(trigger));
    }

    private record IndividualLicenceFixture(UUID licenceId, List<UUID> registrationIds) {}

    @Test
    void delete_whenEmployeeDeactivatesOnlyActiveMarkOfGuardedType_thenThrowLastActiveMarkException() {
        final var bp = storageHelper.store(OnboardedBusinessPartnerGenerator.generate(b -> b.id("BP_TEST_005")));
        final var mark = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .businessPartner(bp)
                .markType(MarkType.MELTERS_MARK)));

        assertThatThrownBy(() -> handlerUnderTest.delete(mark.getId(), RegistrationChangeTrigger.EMPLOYEE_ACTION))
                .isInstanceOf(LastActiveMarkOfTypeCannotBeDeletedException.class);

        final var untouchedRegistration = getRegistrationPort.getById(mark.getId()).orElseThrow();
        assertThat(untouchedRegistration.getDeletedOn()).isNull();
    }
}
