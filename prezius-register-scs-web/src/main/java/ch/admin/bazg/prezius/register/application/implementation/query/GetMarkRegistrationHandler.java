package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetMarkRegistrationQuery;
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
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import lombok.RequiredArgsConstructor;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@TransactionalReadReplica
@Component
class GetMarkRegistrationHandler implements GetMarkRegistrationQuery {

    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final RegistrationImageUrlService registrationImageUrlService;
    private final GetBusinessPartnerService getBusinessPartnerService;
    private final GetRegistrationChangeLogPort getRegistrationChangeLogPort;
    private final GeneratePdfDeepLinkService generatePdfDeepLinkService;
    private final GeneratePublicationDeepLinkService generatePublicationDeepLinkService;
    private final GenerateDocumentsDeepLinkService generateDocumentsDeepLinkService;
    private final RegistrationActionsGuard registrationActionsGuard;
    private final RegistrationActionsService registrationActionsService;

    @Override
    public Output get(final UUID id) {
        final MarkRegistration markRegistration = getMarkRegistrationPort.getById(id).orElseThrow(() -> new RegistrationNotFoundException(id));
        final BusinessPartner businessPartner = getBusinessPartnerService.getByRegistration(markRegistration);
        final String imageUrl = markRegistration.getType() == RegistrationType.MARK ? registrationImageUrlService.generateImageUrlUiDeeplink(markRegistration.getShabSequenceNumber(), markRegistration.getMarkType()) : null;
        final List<MarkFrame> markFrames = markRegistration.getMarkFrameToMarkRegistrationSet().stream().map(MarkFrameToMarkRegistration::getMarkFrame).toList();
        final List<MarkDescriptor> markDescriptors = markRegistration.getMarkDescriptorToMarkRegistrationSet()
                                                                     .stream()
                                                                     .map(MarkDescriptorToMarkRegistration::getMarkDescriptor)
                                                                     .toList();
        final List<RegistrationChangeLog> registrationChangeLogs = getRegistrationChangeLogPort.getAllByRegistrationId(id);
        final Pair<LicenceRegistration, String> licenceRegistrationPair = getLicenceRegistrationPair(markRegistration);
        final DeepLinkMapOutput deepLinkMap = markRegistration.getPdfDocumentId() == null
                ? new DeepLinkMapOutput("", "", "", "")
                : new DeepLinkMapOutput(
                        generatePdfDeepLinkService.getDeepLink(markRegistration.getPdfDocumentId().getDe(), markRegistration.getBusinessId()),
                        generatePdfDeepLinkService.getDeepLink(markRegistration.getPdfDocumentId().getFr(), markRegistration.getBusinessId()),
                        generatePdfDeepLinkService.getDeepLink(markRegistration.getPdfDocumentId().getIt(), markRegistration.getBusinessId()),
                        generatePdfDeepLinkService.getDeepLink(markRegistration.getPdfDocumentId().getEn(), markRegistration.getBusinessId())
                );
        final String registrationBusinessPartnerDocumentsDeeplink = generateDocumentsDeepLinkService.getDossierGroupDeepLink(markRegistration.getBusinessId());
        final String shabPublicationDeeplink = generatePublicationDeepLinkService.getDeepLink(markRegistration.getPublicationId());
        final var deleteAvailability = registrationActionsGuard.determineDeleteAvailability(markRegistration);
        final var renewAvailability = registrationActionsGuard.determineRenewAvailability(markRegistration);
        return new Output(
                registrationActionsService.determine(markRegistration, deleteAvailability, renewAvailability),
                markRegistration,
                businessPartner,
                imageUrl,
                markFrames,
                markDescriptors,
                registrationChangeLogs,
                markRegistration.getStatus(),
                licenceRegistrationPair,
                deepLinkMap,
                registrationBusinessPartnerDocumentsDeeplink,
                shabPublicationDeeplink,
                markRegistration.getPublicationNumber(),
                deleteAvailability.allowed(),
                deleteAvailability.blockReason(),
                deleteAvailability.alternativeRegistrationId(),
                renewAvailability.allowed(),
                renewAvailability.blockReason(),
                renewAvailability.alternativeRegistrationId()
        );
    }

    protected Pair<LicenceRegistration, String> getLicenceRegistrationPair(final MarkRegistration markRegistration) {
        if (markRegistration.getLicenceRegistration() == null) {
            return null;
        }
        final String businessPartnerName = getBusinessPartnerService.getByRegistration(markRegistration.getLicenceRegistration()).getName();
        return Pair.of(markRegistration.getLicenceRegistration(), businessPartnerName);
    }
}
