package ch.admin.bazg.prezius.register.application.ports.in.query;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.BlockReason;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationAction;
import org.springframework.data.util.Pair;

import java.util.List;
import java.util.UUID;

public interface GetMarkRegistrationQuery {

    Output get(UUID id);

    record Output(
            List<RegistrationAction> actions,
            MarkRegistration markRegistration,
            BusinessPartner businessPartner,
            String imageUrl,
            List<MarkFrame> markFrames,
            List<MarkDescriptor> markDescriptors,
            List<RegistrationChangeLog> changeLogs,
            RegistrationStatus registrationStatus,
            Pair<LicenceRegistration, String> licenceRegistrationPair,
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

    record DeepLinkMapOutput(
            String deepLinkDe,
            String deepLinkFr,
            String deepLinkIt,
            String deepLinkEn
    ) {}
}
