package ch.admin.bazg.prezius.register.application.implementation.createregistration;

import ch.admin.bazg.prezius.common.domain.register.AgreementType;
import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.external.GetMarkImageFromInputPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.BusinessPartnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationApplicationGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.Cleanup;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class CreateRegistrationHandlerIT extends ITBase {

    private static final UUID APPLICATION_ID = UUID.randomUUID();
    private static final String BUSINESS_PARTNER_ID = "BP_TEST_001";
    private static final byte[] MARK_IMAGE_BYTES = new byte[]{1, 2, 3, 4, 5};
    private static final MarkImageFile MARK_IMAGE_FILE = new MarkImageFile(MARK_IMAGE_BYTES, "image/png");
    private static final LocalDateTime FIXED_DATE_TIME = LocalDateTime.of(2023, 10, 15, 0, 0);
    private static final LocalDate FIXED_DATE = FIXED_DATE_TIME.toLocalDate();

    private final CreateRegistrationHandler handlerUnderTest;

    @MockitoBean
    private final GetRegistrationApplicationPort getRegistrationApplicationPort;
    @MockitoBean
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;
    @MockitoBean
    private final SendNotificationPort sendNotificationPort;
    @MockitoBean
    private final SendPublishRegistrationCommandPort sendPublishRegistrationCommandPort;
    @MockitoBean
    private final GetMarkImageFromInputPort getMarkImageFromInputPort;
    @MockitoBean
    private final StoreMarkImagePort storeMarkImagePort;

    @Test
    void whenBusinessPartnerDoesNotExist_thenThrowException() {
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a.businessPartnerId("UNKNOWN_BP")));
        
        assertThrows(BusinessPartnerNotFoundException.class, () -> handlerUnderTest.create(APPLICATION_ID));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK"})
    void givenStandaloneMarkApplication_whenCreate_thenSinglePrimaryRegistrationIsCreated(final MarkType markType) {
        final var applicationSubmittedOn = LocalDate.now().minusDays(23);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(markType)
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        final var foundRegistration = registrations.getFirst();
        final var expectedExpiresOn = LocalDate.now().plusYears(20);
        this.assertRegistration(foundRegistration, markType, 100001L, applicationSubmittedOn, expectedExpiresOn);
        assertThat(foundRegistration.getBusinessId()).isEqualTo(markType == MarkType.RESPONSIBILITY_MARK ? "PMRM-100001" : "PMCM-100001");
        assertThat(foundRegistration.getLicenceRegistration()).isNull();
        assertThat(MarkRegistration.class.isAssignableFrom(foundRegistration.getClass())).isTrue();
        assertThat(((MarkRegistration) foundRegistration).getMarkImageSourceRegistrationId()).isNull();
        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(foundRegistration.getId());
        assertThat(changeLogs).hasSize(1);
        this.assertChangeLog(changeLogs.getFirst(), foundRegistration.getId());
        assertThat(changeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.REGISTRATION);
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(foundRegistration.getId()) && r.getDetailType() == markType), eq(APPLICATION_ID), eq(true));
        verify(sendPublishRegistrationCommandPort).sendPublishRegistrationCommand(
                argThat(r -> r.getId().equals(foundRegistration.getId())), eq(RegistrationChangeType.REGISTRATION), eq(APPLICATION_ID));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(foundRegistration.getId())));
        verify(getMarkImageFromInputPort).getMarkImage(APPLICATION_ID);
        verify(storeMarkImagePort).store(
                eq(MARK_IMAGE_FILE),
                eq(markType),
                eq(100001L));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK"})
    void givenMarkImageDownloadFailure_whenCreate_thenRegistrationIsRolledBack(final MarkType markType) {
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(markType)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID))
                .thenThrow(new RuntimeException("Download failed"));

        assertThrows(RuntimeException.class, () -> handlerUnderTest.create(APPLICATION_ID));

        assertThat(registrationJpaRepository.findAll()).isEmpty();
        assertThat(registrationChangeLogJpaRepository.findAll()).isEmpty();
        verify(sendRegistrationCreatedEventPort, never()).sendRegistrationCreatedEvent(any(), any(), eq(true));
        verify(sendNotificationPort, never()).sendRegistrationCreatedNotification(any());
        verify(storeMarkImagePort, never()).store(any(), any(), eq(100001L));
    }

    @ParameterizedTest
    @EnumSource(value = MarkType.class, names = {"RESPONSIBILITY_MARK", "COLLECTIVE_RESPONSIBILITY_MARK"})
    void givenMarkImageStorageFailure_whenCreate_thenRegistrationIsRolledBack(final MarkType markType) {
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(markType)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        doThrow(new RuntimeException("S3 upload failed"))
                .when(storeMarkImagePort).store(any(), any(), eq(100001L));

        assertThrows(RuntimeException.class, () -> handlerUnderTest.create(APPLICATION_ID));

        assertThat(registrationJpaRepository.findAll()).isEmpty();
        assertThat(registrationChangeLogJpaRepository.findAll()).isEmpty();
        verify(sendRegistrationCreatedEventPort, never()).sendRegistrationCreatedEvent(any(), any(), eq(true));
        verify(sendNotificationPort, never()).sendRegistrationCreatedNotification(any());
    }

    @Test
    void whenTypeMELTERS_LICENCE_thenLicenceAndMarkRegistrationsAreCreated() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(5);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.MELTERS_LICENCE)
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(2);

        final var storedLicence = registrations.stream()
                .filter(LicenceRegistration.class::isInstance)
                .map(LicenceRegistration.class::cast)
                .findFirst()
                .orElseThrow();
        final var storedMark = registrations.stream()
                .filter(MarkRegistration.class::isInstance)
                .map(MarkRegistration.class::cast)
                .findFirst()
                .orElseThrow();

        final var expectedExpiresOn = LocalDate.now().plusYears(4);
        this.assertRegistration(storedLicence, LicenceType.MELTERS_LICENCE, 100001L, applicationSubmittedOn, expectedExpiresOn);
        this.assertRegistration(storedMark, MarkType.MELTERS_MARK, 100002L, applicationSubmittedOn, expectedExpiresOn);
        assertThat(storedLicence.getNextSurveillanceDueOn()).isEqualTo(FIXED_DATE);
        assertThat(storedMark.getNextSurveillanceDueOn()).isNull();
        assertThat(storedMark.getLicenceRegistration().getId()).isEqualTo(storedLicence.getId());
        assertThat(storedMark.getExpiresOn()).isEqualTo(storedLicence.getExpiresOn());
        assertThat(storedMark.getMarkImageSourceRegistrationId()).isNull();

        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedMark.getId())), eq(APPLICATION_ID), eq(false));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(storedLicence.getId())));
    }

    @Test
    void whenTypeMELTERS_MARK_thenAdditionalMarkRegistrationIsCreatedAndLinkedToExistingLicence() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(3);
        final var licenceExpiresOn = LocalDate.now().plusYears(3);
        final var existingLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l
                .licenceType(LicenceType.MELTERS_LICENCE)
                .expiresOn(licenceExpiresOn)));
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(MarkType.MELTERS_MARK)
                        .requiredRegistrationId(existingLicence.getId())
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        final var storedMark = registrations.stream()
                .filter(MarkRegistration.class::isInstance)
                .map(MarkRegistration.class::cast)
                .filter(m -> m.getDetailType().equals(MarkType.MELTERS_MARK))
                .findFirst()
                .orElseThrow();

        this.assertRegistration(storedMark, MarkType.MELTERS_MARK, 100001L, applicationSubmittedOn, licenceExpiresOn);
        assertThat(storedMark.getLicenceRegistration().getId()).isEqualTo(existingLicence.getId());
        assertThat(storedMark.getMarkImageSourceRegistrationId()).isNull();
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedMark.getId())), eq(APPLICATION_ID), eq(true));
    }

    @Test
    void whenTypeINDIVIDUAL_MELTERS_LICENCE_thenLicenceAndMarkRegistrationsAreCreated() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(5);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(2);

        final var storedLicence = registrations.stream()
                .filter(LicenceRegistration.class::isInstance)
                .map(LicenceRegistration.class::cast)
                .findFirst()
                .orElseThrow();
        final var storedMark = registrations.stream()
                .filter(MarkRegistration.class::isInstance)
                .map(MarkRegistration.class::cast)
                .findFirst()
                .orElseThrow();

        final var licenceExpiresOn = LocalDate.now().plusYears(20);
        final var markExpiresOn = LocalDate.now().plusYears(20);
        assertThat(storedLicence.getShabSequenceNumber()).isEqualTo(100001L);
        this.assertRegistration(storedLicence, LicenceType.INDIVIDUAL_MELTERS_LICENCE, 100001L, applicationSubmittedOn, licenceExpiresOn);
        assertThat(storedMark.getShabSequenceNumber()).isEqualTo(100002L);
        this.assertRegistration(storedMark, MarkType.INDIVIDUAL_MELTERS_MARK, 100002L, applicationSubmittedOn, markExpiresOn);
        assertThat(storedLicence.getNextSurveillanceDueOn()).isNull();
        assertThat(storedMark.getNextSurveillanceDueOn()).isNull();

        assertThat(storedMark.getLicenceRegistration().getId()).isEqualTo(storedLicence.getId());
        assertThat(storedMark.getExpiresOn()).isEqualTo(storedLicence.getExpiresOn());
        assertThat(storedMark.getMarkImageSourceRegistrationId()).isNull();

        final var licenceChangeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedLicence.getId());
        assertThat(licenceChangeLogs).hasSize(1);
        this.assertChangeLog(licenceChangeLogs.getFirst(), storedLicence.getId());
        final var markChangeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedMark.getId());
        assertThat(markChangeLogs).hasSize(1);
        this.assertChangeLog(markChangeLogs.getFirst(), storedMark.getId());

        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedMark.getId())), eq(APPLICATION_ID), eq(false));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(
                argThat(r -> r.getId().equals(storedLicence.getId())));
        verify(getMarkImageFromInputPort).getMarkImage(
                argThat(applicationId -> applicationId.equals(APPLICATION_ID)));
        verify(storeMarkImagePort).store(
                argThat(file -> file.contentType().equals("image/png") && file.content().length == MARK_IMAGE_BYTES.length),
                eq(MarkType.INDIVIDUAL_MELTERS_MARK),
                eq(100002L));
    }

    @Test
    void whenTypeINDIVIDUAL_MELTERS_MARK_thenAdditionalMarkRegistrationIsCreatedAndLinkedToExistingLicence() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(3);
        final var licenceExpiresOn = LocalDate.now().plusYears(15);
        final var existingLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l
                .licenceType(LicenceType.INDIVIDUAL_MELTERS_LICENCE)
                .expiresOn(licenceExpiresOn)));
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(MarkType.INDIVIDUAL_MELTERS_MARK)
                        .requiredRegistrationId(existingLicence.getId())
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(2);

        final var storedMark = registrations.stream()
                .filter(MarkRegistration.class::isInstance)
                .map(MarkRegistration.class::cast)
                .findFirst()
                .orElseThrow();

        this.assertRegistration(storedMark, MarkType.INDIVIDUAL_MELTERS_MARK, 100001L, applicationSubmittedOn, existingLicence.getExpiresOn());
        assertThat(storedMark.getLicenceRegistration().getId()).isEqualTo(existingLicence.getId());
        assertThat(storedMark.getMarkImageSourceRegistrationId()).isNull();

        final var markChangeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedMark.getId());
        assertThat(markChangeLogs).hasSize(1);
        this.assertChangeLog(markChangeLogs.getFirst(), storedMark.getId());
        assertThat(markChangeLogs.getFirst().getChangeType()).isEqualTo(RegistrationChangeType.REGISTRATION);

        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedMark.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(
                argThat(r -> r.getId().equals(storedMark.getId())));
        verify(getMarkImageFromInputPort).getMarkImage(APPLICATION_ID);
        verify(storeMarkImagePort).store(
                argThat(file -> file.contentType().equals("image/png") && file.content().length == MARK_IMAGE_BYTES.length),
                eq(MarkType.INDIVIDUAL_MELTERS_MARK),
                eq(100001L));
    }

    @Test
    void whenTypeINDIVIDUAL_MELTERS_MARK_andRequiredLicenceNotFound_thenRequiredRegistrationNotFoundExceptionIsThrown() {
        final var nonExistingLicenceId = UUID.randomUUID();
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(MarkType.INDIVIDUAL_MELTERS_MARK)
                        .requiredRegistrationId(nonExistingLicenceId)));

        assertThrows(RequiredRegistrationNotFoundException.class, () -> handlerUnderTest.create(APPLICATION_ID));

        assertThat(registrationJpaRepository.findAll()).isEmpty();
        verifyNoInteractions(sendRegistrationCreatedEventPort);
        verifyNoInteractions(sendNotificationPort);
        verifyNoInteractions(getMarkImageFromInputPort);
        verifyNoInteractions(storeMarkImagePort);
    }

    @Test
    void whenTypeASSAYER_LICENCE_thenLicenceAndMarkRegistrationsAreCreatedWithNullExpiry() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(2);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ASSAYER_LICENCE)
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(2);

        final var storedLicence = registrations.stream()
                .filter(LicenceRegistration.class::isInstance)
                .map(LicenceRegistration.class::cast)
                .findFirst()
                .orElseThrow();
        final var storedMark = registrations.stream()
                .filter(MarkRegistration.class::isInstance)
                .map(MarkRegistration.class::cast)
                .findFirst()
                .orElseThrow();

        this.assertRegistration(storedLicence, LicenceType.ASSAYER_LICENCE, 100001L, applicationSubmittedOn, null);
        this.assertRegistration(storedMark, MarkType.ASSAYERS_MARK, 100002L, applicationSubmittedOn, null);
        assertThat(storedLicence.getNextSurveillanceDueOn()).isEqualTo(FIXED_DATE);
        assertThat(storedMark.getNextSurveillanceDueOn()).isNull();
        assertThat(storedMark.getLicenceRegistration().getId()).isEqualTo(storedLicence.getId());
        assertThat(storedMark.getExpiresOn()).isNull();
        assertThat(storedMark.getMarkImageSourceRegistrationId()).isNull();

        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedMark.getId())), eq(APPLICATION_ID), eq(false));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(storedLicence.getId())));
    }

    @Test
    void whenTypeASSAYERS_MARK_thenAdditionalMarkRegistrationIsCreatedWithNullExpiryLinkedToLicence() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(1);
        final var existingLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l
                .licenceType(LicenceType.ASSAYER_LICENCE)
                .expiresOn(null)));
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(MarkType.ASSAYERS_MARK)
                        .requiredRegistrationId(existingLicence.getId())
                        .submittedAt(applicationSubmittedOn)));
        Mockito.when(getMarkImageFromInputPort.getMarkImage(APPLICATION_ID)).thenReturn(MARK_IMAGE_FILE);
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        final var storedMark = registrations.stream()
                .filter(MarkRegistration.class::isInstance)
                .map(MarkRegistration.class::cast)
                .filter(m -> m.getDetailType().equals(MarkType.ASSAYERS_MARK))
                .findFirst()
                .orElseThrow();

        this.assertRegistration(storedMark, MarkType.ASSAYERS_MARK, 100001L, applicationSubmittedOn, null);
        assertThat(storedMark.getLicenceRegistration().getId()).isEqualTo(existingLicence.getId());
        assertThat(storedMark.getMarkImageSourceRegistrationId()).isNull();
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedMark.getId())), eq(APPLICATION_ID), eq(true));
    }

    @Test
    void whenTypePURCHASE_REGISTRATION_thenLicenceRegistrationIsCreated() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(4);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.PURCHASE_REGISTRATION)
                        .submittedAt(applicationSubmittedOn)));
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        final var storedLicence = (LicenceRegistration) registrations.getFirst();
        this.assertRegistration(storedLicence, LicenceType.PURCHASE_REGISTRATION, 100001L, applicationSubmittedOn, null);
        assertThat(storedLicence.getNextSurveillanceDueOn()).isEqualTo(FIXED_DATE.plusYears(4));
        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedLicence.getId());
        assertThat(changeLogs).hasSize(1);
        this.assertChangeLog(changeLogs.getFirst(), storedLicence.getId());
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(storedLicence.getId())));
        verifyNoInteractions(getMarkImageFromInputPort);
        verifyNoInteractions(storeMarkImagePort);
    }

    @Test
    void whenTypePURCHASE_LICENCE_thenLicenceRegistrationIsCreated() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(6);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.PURCHASE_LICENCE)
                        .submittedAt(applicationSubmittedOn)));
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        assertThat(registrations).hasSize(1);
        final var storedLicence = (LicenceRegistration) registrations.getFirst();
        this.assertRegistration(storedLicence, LicenceType.PURCHASE_LICENCE, 100001L, applicationSubmittedOn, FIXED_DATE.plusYears(4));
        assertThat(storedLicence.getNextSurveillanceDueOn()).isNull();
        assertThat(storedLicence.getLicenceRegistration()).isNull();
        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedLicence.getId());
        assertThat(changeLogs).hasSize(1);
        this.assertChangeLog(changeLogs.getFirst(), storedLicence.getId());
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(storedLicence.getId())));
        verifyNoInteractions(getMarkImageFromInputPort);
        verifyNoInteractions(storeMarkImagePort);
    }

    @Test
    void whenTypeADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING_thenLicenceRegistrationIsCreatedAndLinkedToRequiredLicence() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(1);
        final var requiredLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l
                .licenceType(LicenceType.ASSAYER_LICENCE)
                .expiresOn(null)));
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                        .requiredRegistrationId(requiredLicence.getId())
                        .submittedAt(applicationSubmittedOn)));
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        final var storedLicence = registrations.stream()
                .filter(LicenceRegistration.class::isInstance)
                .map(LicenceRegistration.class::cast)
                .filter(l -> l.getDetailType().equals(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING))
                .findFirst()
                .orElseThrow();

        this.assertRegistration(storedLicence, LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, 100001L, applicationSubmittedOn, null);
        assertThat(storedLicence.getNextSurveillanceDueOn()).isEqualTo(LocalDate.of(2024, 1, 1));
        assertThat(storedLicence.getLicenceRegistration().getId()).isEqualTo(requiredLicence.getId());
        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedLicence.getId());
        assertThat(changeLogs).hasSize(1);
        this.assertChangeLog(changeLogs.getFirst(), storedLicence.getId());
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(storedLicence.getId())));
        verifyNoInteractions(getMarkImageFromInputPort);
        verifyNoInteractions(storeMarkImagePort);
    }

    @Test
    void whenTypeADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING_andRegisteredOnIsAlreadyFirstOfJanuary_thenNextSurveillanceDueOnIsSameDate() {
        final var fixedDateTimeOnJanuaryFirst = LocalDateTime.of(2024, 1, 1, 0, 0);
        final var fixedDateOnJanuaryFirst = fixedDateTimeOnJanuaryFirst.toLocalDate();
        final var applicationSubmittedOn = fixedDateOnJanuaryFirst.minusDays(1);
        final var requiredLicence = storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l
                .licenceType(LicenceType.ASSAYER_LICENCE)
                .expiresOn(null)));
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                        .requiredRegistrationId(requiredLicence.getId())
                        .submittedAt(applicationSubmittedOn)));
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(fixedDateTimeOnJanuaryFirst);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(fixedDateOnJanuaryFirst);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        final var storedLicence = registrations.stream()
                .filter(LicenceRegistration.class::isInstance)
                .map(LicenceRegistration.class::cast)
                .filter(l -> l.getDetailType().equals(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING))
                .findFirst()
                .orElseThrow();

        assertThat(storedLicence.getNextSurveillanceDueOn()).isEqualTo(fixedDateOnJanuaryFirst);
    }

    @Test
    void whenTypeADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING_andRequiredLicenceNotFound_thenRequiredRegistrationNotFoundExceptionIsThrown() {
        final var nonExistingLicenceId = UUID.randomUUID();
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                        .requiredRegistrationId(nonExistingLicenceId)));

        assertThrows(RequiredRegistrationNotFoundException.class, () -> handlerUnderTest.create(APPLICATION_ID));

        assertThat(registrationJpaRepository.findAll()).isEmpty();
        verifyNoInteractions(sendRegistrationCreatedEventPort);
        verifyNoInteractions(sendNotificationPort);
        verifyNoInteractions(getMarkImageFromInputPort);
        verifyNoInteractions(storeMarkImagePort);
    }

    @Test
    void whenTypeADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING_andRequiredRegistrationIdIsNull_thenLicenceRegistrationIsCreatedWithoutRequiredLicence() {
        final var applicationSubmittedOn = LocalDate.now().minusDays(1);
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a
                        .id(APPLICATION_ID)
                        .registrationDetailType(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING)
                        .requiredRegistrationId(null)
                        .submittedAt(applicationSubmittedOn)));
        @Cleanup
        final MockedStatic<LocalDateTime> mockedStatic = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDateTime::now).thenReturn(FIXED_DATE_TIME);
        @Cleanup
        final MockedStatic<LocalDate> mockedStaticDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStaticDate.when(LocalDate::now).thenReturn(FIXED_DATE);

        handlerUnderTest.create(APPLICATION_ID);

        final var registrations = registrationJpaRepository.findAll();
        final var storedLicence = registrations.stream()
                .filter(LicenceRegistration.class::isInstance)
                .map(LicenceRegistration.class::cast)
                .filter(l -> l.getDetailType().equals(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING))
                .findFirst()
                .orElseThrow();

        this.assertRegistration(storedLicence, LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, 100001L, applicationSubmittedOn, null);
        assertThat(storedLicence.getLicenceRegistration()).isNull();
        final var changeLogs = registrationChangeLogJpaRepository.getByRegistrationId(storedLicence.getId());
        assertThat(changeLogs).hasSize(1);
        this.assertChangeLog(changeLogs.getFirst(), storedLicence.getId());
        verify(sendRegistrationCreatedEventPort).sendRegistrationCreatedEvent(
                argThat(r -> r.getId().equals(storedLicence.getId())), eq(APPLICATION_ID), eq(true));
        verify(sendNotificationPort).sendRegistrationCreatedNotification(argThat(r -> r.getId().equals(storedLicence.getId())));
        verifyNoInteractions(getMarkImageFromInputPort);
        verifyNoInteractions(storeMarkImagePort);
    }

    @Test
    void whenTypeAGREEMENT_TYPE_ONE_thenNotSupportedExceptionIsThrown() {
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a.registrationDetailType(AgreementType.AGREEMENT_TYPE_ONE)));

        assertThrows(RegistrationDetailTypeNotSupportedException.class, () -> handlerUnderTest.create(APPLICATION_ID));
    }

    @Test
    void whenTypeAGREEMENT_TYPE_TWO_thenNotSupportedExceptionIsThrown() {
        Mockito.when(getRegistrationApplicationPort.getById(APPLICATION_ID)).thenReturn(
                RegistrationApplicationGenerator.generate(a -> a.registrationDetailType(AgreementType.AGREEMENT_TYPE_TWO)));

        assertThrows(RegistrationDetailTypeNotSupportedException.class, () -> handlerUnderTest.create(APPLICATION_ID));
    }

    private void assertRegistration(final Registration registration,
                                    final ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType expectedDetailType,
                                    final long expectedShabSequenceNumber,
                                    final LocalDate expectedAppliedOn,
                                    final LocalDate expectedExpiresOn) {
        assertThat(registration.getType()).isEqualTo(expectedDetailType.getType());
        assertThat(registration.getDetailType()).isEqualTo(expectedDetailType);
        assertThat(registration.getShabSequenceNumber()).isEqualTo(expectedShabSequenceNumber);
        assertThat(registration.getBusinessPartner().getId()).isEqualTo(BUSINESS_PARTNER_ID);
        assertThat(registration.getAppliedOn()).isEqualTo(expectedAppliedOn);
        assertThat(registration.getRegisteredOn()).isEqualTo(FIXED_DATE);
        assertThat(registration.getValidFrom()).isEqualTo(FIXED_DATE);
        assertThat(registration.getExpiresOn()).isEqualTo(expectedExpiresOn);
        assertThat(registration.getCreatedAt()).isEqualTo(FIXED_DATE_TIME);
    }

    private void assertChangeLog(final RegistrationChangeLog registrationChangeLog, final UUID expectedRegistrationId) {
        assertThat(registrationChangeLog.getId()).isNotNull();
        assertThat(registrationChangeLog.getChangeType()).isEqualTo(RegistrationChangeType.REGISTRATION);
        assertThat(registrationChangeLog.getRegistration().getId()).isEqualTo(expectedRegistrationId);
        assertThat(registrationChangeLog.getChangedOn()).isEqualTo(LocalDate.now());
        assertThat(registrationChangeLog.getTrigger()).isEqualTo(RegistrationChangeTrigger.APPLICATION);
        assertThat(registrationChangeLog.getApplicationId()).isEqualTo(CreateRegistrationHandlerIT.APPLICATION_ID);
    }
}
