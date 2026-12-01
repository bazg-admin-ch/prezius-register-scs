package ch.admin.bazg.prezius.register.application.ports.in.query;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import lombok.Builder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

public interface GetLicenceRegistrationQuery {

    Output get(UUID id);

    @Builder
    record Output(
            List<RegistrationAction> actions,
            LicenceRegistration licenceRegistration,
            BusinessPartner businessPartner,
            List<RegistrationChangeLog> changeLogs,
            RegistrationStatus registrationStatus,
            List<ContainerMarkRegistrationOutput> markRegistrations,
            DeepLinkMapOutput deepLinkMap,
            String registrationBusinessPartnerDocumentsDeeplink,
            String shabPublicationDeeplink,
            String publicationNumber,
            boolean deletable,
            BlockReason deleteBlockReason,
            UUID deleteAlternativeRegistrationId,
            boolean renewable,
            BlockReason renewBlockReason,
            UUID renewAlternativeRegistrationId
    ) {}

    @Builder
    record ContainerMarkRegistrationOutput(
            MarkRegistration markRegistration,
            String businessPartnerName,
            URI imageUrl
    ) {
    }

    record DeepLinkMapOutput(
            String deepLinkDe,
            String deepLinkFr,
            String deepLinkIt,
            String deepLinkEn
    ) {}
}
