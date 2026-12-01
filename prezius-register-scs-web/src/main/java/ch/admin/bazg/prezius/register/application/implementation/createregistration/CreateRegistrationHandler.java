package ch.admin.bazg.prezius.register.application.implementation.createregistration;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.exceptions.PreziusValidationException;
import ch.admin.bazg.prezius.register.application.RegistrationExpirationProperties;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.CreateRegistrationUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.FetchStoredMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.GetRegistrationApplicationPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendPublishRegistrationCommandPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.StoreMarkImagePort;
import ch.admin.bazg.prezius.register.application.ports.out.external.GetMarkImageFromInputPort;
import ch.admin.bazg.prezius.register.application.ports.out.message.SendNotificationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetOnboardedBusinessPartnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationSequenceNumberPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.domain.exception.BusinessPartnerNotFoundException;
import ch.admin.bazg.prezius.register.domain.exception.MarkImageNotFoundException;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationApplication;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
@Slf4j
class CreateRegistrationHandler implements CreateRegistrationUseCase {

    private static final int PURCHASE_REGISTRATION_SURVEILLANCE_INTERVAL_YEARS = 4;

    private final GetRegistrationApplicationPort getRegistrationApplicationPort;
    private final GetOnboardedBusinessPartnerPort getOnboardedBusinessPartnerPort;
    private final GetRegistrationSequenceNumberPort getRegistrationSequenceNumberPort;
    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final StoreRegistrationChangeLogPort storeRegistrationChangeLogPort;
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;
    private final SendPublishRegistrationCommandPort sendPublishRegistrationCommandPort;
    private final SendNotificationPort sendNotificationPort;
    private final RegistrationExpirationProperties registrationExpirationProperties;
    private final GetMarkFramesPort getMarkFramesPort;
    private final GetMarkDescriptorPort getMarkDescriptorPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final FetchStoredMarkImagePort fetchStoredMarkImagePort;
    private final GetMarkImageFromInputPort getMarkImageFromInputPort;
    private final StoreMarkImagePort storeMarkImagePort;

    @Override
    public void create(final UUID applicationId) {
        final var createdByApplication = getRegistrationApplicationPort.getById(applicationId);
        final var businessPartner = getOnboardedBusinessPartnerPort
                .getById(createdByApplication.businessPartnerId())
                .orElseThrow(() -> new BusinessPartnerNotFoundException(createdByApplication.businessPartnerId()));
        final var appliedOn = createdByApplication.submittedAt();
        final var primaryRegistration = createRegistrations(createdByApplication, businessPartner, appliedOn);

        sendNotificationPort.sendRegistrationCreatedNotification(primaryRegistration);
    }

    private Registration createRegistrations(final RegistrationApplication application, final OnboardedBusinessPartner businessPartner, final LocalDate appliedOn) {
        return switch (application.registrationDetailType()) {
            case MarkType.RESPONSIBILITY_MARK, MarkType.COLLECTIVE_RESPONSIBILITY_MARK -> {
                final var markData = prepareMarkRegistration(application);
                final var expiresOn = LocalDate.now().plusYears(
                        registrationExpirationProperties.getExpirationYearsFor(application.registrationDetailType()));
                yield createSingleMarkRegistration(application, (MarkType) application.registrationDetailType(),
                        businessPartner, appliedOn, expiresOn, markData);
            }
            case LicenceType.INDIVIDUAL_MELTERS_LICENCE -> createLicenceWithMark(application, MarkType.INDIVIDUAL_MELTERS_MARK, LicenceType.INDIVIDUAL_MELTERS_LICENCE, businessPartner, appliedOn);
            case MarkType.INDIVIDUAL_MELTERS_MARK -> createAdditionalMarkForLicense(application, MarkType.INDIVIDUAL_MELTERS_MARK, businessPartner, appliedOn);
            case LicenceType.MELTERS_LICENCE -> createLicenceWithMark(application, MarkType.MELTERS_MARK, LicenceType.MELTERS_LICENCE, businessPartner, appliedOn);
            case MarkType.MELTERS_MARK -> createAdditionalMarkForLicense(application, MarkType.MELTERS_MARK, businessPartner, appliedOn);
            case LicenceType.ASSAYER_LICENCE -> createLicenceWithMark(application, MarkType.ASSAYERS_MARK, LicenceType.ASSAYER_LICENCE, businessPartner, appliedOn);
            case MarkType.ASSAYERS_MARK -> createAdditionalMarkForLicense(application, MarkType.ASSAYERS_MARK, businessPartner, appliedOn);
            case LicenceType.PURCHASE_REGISTRATION -> createSingleLicenceRegistration(application, LicenceType.PURCHASE_REGISTRATION, businessPartner, appliedOn);
            case LicenceType.PURCHASE_LICENCE -> createSingleLicenceRegistration(application, LicenceType.PURCHASE_LICENCE, businessPartner, appliedOn);
            case LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING -> createAdditionalLicenceForTradingInBanking(application, businessPartner, appliedOn);
            case null, default -> throw new RegistrationDetailTypeNotSupportedException(application.registrationDetailType());
        };
    }

    private Registration createSingleMarkRegistration(final RegistrationApplication createdByApplication, final MarkType markType, final OnboardedBusinessPartner businessPartner,
                                                      final LocalDate appliedOn, final LocalDate expiresOn, final MarkRegistrationData markData) {
        final var sequenceNumber = getRegistrationSequenceNumberPort.incrementAndGetSequenceNumber();
        final var markRegistration = MarkRegistration.createNew(
                markType, sequenceNumber, businessPartner,
                "", appliedOn,
                null, null, false,
                createdByApplication.markImageSourceRegistrationId(), expiresOn);
        markData.applyTo(markRegistration);
        final var newRegistration = storeRegistrationPort.store(markRegistration);

        log.info("Storing mark image for application {} as {}/{}", createdByApplication.id(), markType, sequenceNumber);
        storeMarkImagePort.store(markData.image(), markType, sequenceNumber);
        publishCreatedEvent(newRegistration, markType, createdByApplication);
        createChangeLogForNewRegistration(newRegistration, createdByApplication.id());
        return newRegistration;
    }

    private Registration createLicenceWithMark(final RegistrationApplication application, final MarkType markType, final LicenceType licenceType, final OnboardedBusinessPartner businessPartner, final LocalDate appliedOn) {
        // Validate the mark before allocating even the licence's sequence number.
        final var markData = prepareMarkRegistration(application);
        final var storedLicence = createLicenceRegistration(licenceType, businessPartner, appliedOn);
        final var singleMarkRegistration = (MarkRegistration) createSingleMarkRegistration(
                application, markType, businessPartner, appliedOn, storedLicence.getExpiresOn(), markData);
        singleMarkRegistration.assignLicenceRegistration(storedLicence);
        publishCreatedEvent(storedLicence, licenceType, application);
        createChangeLogForNewRegistration(storedLicence, application.id());

        return storedLicence;
    }

    private Registration createSingleLicenceRegistration(final RegistrationApplication application, final LicenceType licenceType,
                                                         final OnboardedBusinessPartner businessPartner, final LocalDate appliedOn) {
        final var storedLicence = createLicenceRegistration(licenceType, businessPartner, appliedOn);
        publishCreatedEvent(storedLicence, licenceType, application);
        createChangeLogForNewRegistration(storedLicence, application.id());
        return storedLicence;
    }

    private LicenceRegistration createLicenceRegistration(final LicenceType licenceType, final OnboardedBusinessPartner businessPartner, final LocalDate appliedOn) {
        final long licenceSequenceNumber = getRegistrationSequenceNumberPort.incrementAndGetSequenceNumber();
        final LocalDate registeredOn = LocalDate.now();
        final LocalDate licenceExpiresOn = registrationExpirationProperties.findOptionalExpirationYearsFor(licenceType)
                                                                           .map(registeredOn::plusYears)
                                                                           .orElse(null);
        final LocalDate nextSurveillanceDueOn = calculateNextSurveillanceDueOn(licenceType, registeredOn);
        return (LicenceRegistration) storeRegistrationPort.store(LicenceRegistration.createNew(
                licenceType, licenceSequenceNumber, businessPartner, "", appliedOn, registeredOn, registeredOn, licenceExpiresOn, nextSurveillanceDueOn));
    }

    private LocalDate calculateNextSurveillanceDueOn(final LicenceType licenceType, final LocalDate registeredOn) {
        return switch (licenceType) {
            case PURCHASE_REGISTRATION -> registeredOn.plusYears(PURCHASE_REGISTRATION_SURVEILLANCE_INTERVAL_YEARS);
            case MELTERS_LICENCE, ASSAYER_LICENCE -> registeredOn;
            case ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING -> nextJanuaryFirst(registeredOn);
            default -> null;
        };
    }

    private static LocalDate nextJanuaryFirst(final LocalDate date) {
        return date.getMonth() == Month.JANUARY && date.getDayOfMonth() == 1
                ? date
                : LocalDate.of(date.getYear() + 1, Month.JANUARY, 1);
    }

    private Registration createAdditionalLicenceForTradingInBanking(final RegistrationApplication application, final OnboardedBusinessPartner businessPartner, final LocalDate appliedOn) {
        final var requiredRegistration = application.requiredRegistrationId() == null
                ? null
                : getLicenceRegistrationPort.getById(application.requiredRegistrationId())
                                            .orElseThrow(() -> new RequiredRegistrationNotFoundException(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, application.requiredRegistrationId()));
        final var storedLicence = createLicenceRegistration(LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, businessPartner, appliedOn);
        storedLicence.assignLicenceRegistration(requiredRegistration);
        publishCreatedEvent(storedLicence, LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING, application);
        createChangeLogForNewRegistration(storedLicence, application.id());
        return storedLicence;
    }

    private Registration createAdditionalMarkForLicense(final RegistrationApplication application, final MarkType markType, final OnboardedBusinessPartner businessPartner, final LocalDate appliedOn) {
        final var requiredRegistration = getLicenceRegistrationPort.getById(application.requiredRegistrationId())
                                                                    .orElseThrow(() -> new RequiredRegistrationNotFoundException(markType, application.requiredRegistrationId()));
        final var markData = prepareMarkRegistration(application);
        final var markRegistration = (MarkRegistration) createSingleMarkRegistration(
                application, markType, businessPartner, appliedOn, requiredRegistration.getExpiresOn(), markData);
        markRegistration.assignLicenceRegistration(requiredRegistration);
        return markRegistration;
    }

    private MarkRegistrationData prepareMarkRegistration(final RegistrationApplication application) {
        final var sourceRegistrationId = application.markImageSourceRegistrationId();
        if (sourceRegistrationId != null) {
            // A referenced source supplies all attributes and the image, even when its attributes are empty.
            return prepareFromSourceRegistration(sourceRegistrationId);
        }

        return prepareFromApplication(application);
    }

    private MarkRegistrationData prepareFromSourceRegistration(final UUID sourceRegistrationId) {
        final var source = getMarkRegistrationPort.getById(sourceRegistrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(sourceRegistrationId));
        final var frames = source.getMarkFrameToMarkRegistrationSet().stream()
                .map(MarkFrameToMarkRegistration::getMarkFrame).toList();
        final var descriptors = source.getMarkDescriptorToMarkRegistrationSet().stream()
                .map(MarkDescriptorToMarkRegistration::getMarkDescriptor).toList();
        final var image = fetchStoredMarkImagePort.fetch(source.getMarkType(), source.getShabSequenceNumber())
                .orElseThrow(() -> new MarkImageNotFoundException(source.getMarkType(), source.getShabSequenceNumber()));

        return new MarkRegistrationData(source.getCharactersCombination(), source.getNumbersCombination(), frames, descriptors, image);
    }

    private MarkRegistrationData prepareFromApplication(final RegistrationApplication application) {
        final var frames = resolveMarkFrames(application.markFrameIds());
        final var descriptors = resolveMarkDescriptors(application.markDescriptorIds());
        final var image = getMarkImageFromInputPort.getMarkImage(application.id());

        return new MarkRegistrationData(application.charactersCombination(), application.numbersCombination(),
                frames, descriptors, image);
    }

    private List<MarkFrame> resolveMarkFrames(final List<UUID> ids) {
        return distinct(ids).stream()
                .map(id -> getMarkFramesPort.getById(id)
                        .orElseThrow(() -> new PreziusValidationException("Unknown mark frame ID: " + id)))
                .toList();
    }

    private List<MarkDescriptor> resolveMarkDescriptors(final List<UUID> ids) {
        return distinct(ids).stream()
                .map(id -> getMarkDescriptorPort.getById(id)
                        .orElseThrow(() -> new PreziusValidationException("Unknown mark descriptor ID: " + id)))
                .toList();
    }

    private List<UUID> distinct(final List<UUID> ids) {
        return ids == null ? List.of() : ids.stream().distinct().toList();
    }

    private void publishCreatedEvent(final Registration newRegistration, final RegistrationDetailType inputDetailType, final RegistrationApplication createdByApplication) {
        final boolean isPrimaryRegistration = inputDetailType.equals(createdByApplication.registrationDetailType());
        sendRegistrationCreatedEventPort.sendRegistrationCreatedEvent(newRegistration, createdByApplication.id(), isPrimaryRegistration);
        sendPublishRegistrationCommandPort.sendPublishRegistrationCommand(newRegistration, RegistrationChangeType.REGISTRATION, createdByApplication.id());
    }

    private void createChangeLogForNewRegistration(final Registration newRegistration, final UUID createdByApplicationId) {
        final var changeLog = RegistrationChangeLog.createNew(
                RegistrationChangeType.REGISTRATION, newRegistration, RegistrationChangeTrigger.APPLICATION, createdByApplicationId);
        storeRegistrationChangeLogPort.store(changeLog);
    }
}
