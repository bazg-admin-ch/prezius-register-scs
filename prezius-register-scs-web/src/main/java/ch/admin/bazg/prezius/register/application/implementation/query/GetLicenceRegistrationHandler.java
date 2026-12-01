package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.register.application.RegistrationImageProperties;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetLicenceRegistrationQuery;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.services.GenerateDocumentsDeepLinkService;
import ch.admin.bazg.prezius.register.application.services.GeneratePdfDeepLinkService;
import ch.admin.bazg.prezius.register.application.services.GeneratePublicationDeepLinkService;
import ch.admin.bazg.prezius.register.application.services.GetBusinessPartnerService;
import ch.admin.bazg.prezius.register.application.services.RegistrationActionsGuard;
import ch.admin.bazg.prezius.register.application.services.RegistrationActionsService;
import ch.admin.bazg.prezius.register.application.services.RegistrationImageUrlService;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@TransactionalReadReplica
@Component
class GetLicenceRegistrationHandler implements GetLicenceRegistrationQuery {

    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final RegistrationImageUrlService registrationImageUrlService;
    private final GetBusinessPartnerService getBusinessPartnerService;
    private final GetRegistrationChangeLogPort getRegistrationChangeLogPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final GeneratePdfDeepLinkService generatePdfDeepLinkService;
    private final GeneratePublicationDeepLinkService generatePublicationDeepLinkService;
    private final GenerateDocumentsDeepLinkService generateDocumentsDeepLinkService;
    private final RegistrationActionsGuard registrationActionsGuard;
    private final RegistrationActionsService registrationActionsService;

    @Override
    public Output get(final UUID id) {
        final LicenceRegistration licenceRegistration = getLicenceRegistrationPort.getById(id).orElseThrow(() -> new RegistrationNotFoundException(id));
        final BusinessPartner businessPartner = getBusinessPartnerService.getByRegistration(licenceRegistration);
        final List<RegistrationChangeLog> registrationChangeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(id);
        final var containedMarkOutputList = getMarkRegistrationPort
                .getAllByLicenceRegistrationId(id)
                .stream()
                .map(markRegistration ->
                             ContainerMarkRegistrationOutput.builder()
                                                            .markRegistration(markRegistration)
                                                            .businessPartnerName(getBusinessPartnerService.getByRegistration(markRegistration).getName())
                                                            .imageUrl(URI.create(registrationImageUrlService.generateImageUrlUiDeeplink(markRegistration.getShabSequenceNumber(), markRegistration.getMarkType())))
                                                            .build())
                .toList();
        final DeepLinkMapOutput deepLinkMap = licenceRegistration.getPdfDocumentId() == null
                ? new DeepLinkMapOutput("", "", "", "")
                : new DeepLinkMapOutput(
                        generatePdfDeepLinkService.getDeepLink(licenceRegistration.getPdfDocumentId().getDe(), licenceRegistration.getBusinessId()),
                        generatePdfDeepLinkService.getDeepLink(licenceRegistration.getPdfDocumentId().getFr(), licenceRegistration.getBusinessId()),
                        generatePdfDeepLinkService.getDeepLink(licenceRegistration.getPdfDocumentId().getIt(), licenceRegistration.getBusinessId()),
                        generatePdfDeepLinkService.getDeepLink(licenceRegistration.getPdfDocumentId().getEn(), licenceRegistration.getBusinessId())
                );
        final String registrationBusinessPartnerDocumentsDeeplink = generateDocumentsDeepLinkService.getDossierGroupDeepLink(licenceRegistration.getBusinessId());
        final String shabPublicationDeeplink = generatePublicationDeepLinkService.getDeepLink(licenceRegistration.getPublicationId());
        final var deleteAvailability = registrationActionsGuard.determineDeleteAvailability(licenceRegistration);
        final var renewAvailability = registrationActionsGuard.determineRenewAvailability(licenceRegistration);
        return new Output(
                registrationActionsService.determine(licenceRegistration, deleteAvailability, renewAvailability),
                licenceRegistration,
                businessPartner,
                registrationChangeLogs,
                licenceRegistration.getStatus(),
                containedMarkOutputList,
                deepLinkMap,
                registrationBusinessPartnerDocumentsDeeplink,
                shabPublicationDeeplink,
                licenceRegistration.getPublicationNumber(),
                deleteAvailability.allowed(),
                deleteAvailability.blockReason(),
                deleteAvailability.alternativeRegistrationId(),
                renewAvailability.allowed(),
                renewAvailability.blockReason(),
                renewAvailability.alternativeRegistrationId()
        );
    }
}
