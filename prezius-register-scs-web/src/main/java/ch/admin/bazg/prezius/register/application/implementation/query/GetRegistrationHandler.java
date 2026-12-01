package ch.admin.bazg.prezius.register.application.implementation.query;

import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.application.ports.in.query.GetRegistrationQuery;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.services.GetBusinessPartnerService;
import ch.admin.bazg.prezius.register.application.services.RegistrationImageUrlService;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.properties.ApplicationUrlProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RequiredArgsConstructor
@TransactionalReadReplica
@Component
class GetRegistrationHandler implements GetRegistrationQuery {

    private final GetRegistrationPort getRegistrationPort;
    private final GetBusinessPartnerService getBusinessPartnerService;
    private final RegistrationImageUrlService registrationImageUrlService;
    private final ApplicationUrlProperties applicationUrlProperties;

    @Override
    public Output get(final UUID id) {
        final Registration registration = getRegistrationPort.getById(id).orElseThrow(() -> new RegistrationNotFoundException(id));
        final BusinessPartner businessPartner = getBusinessPartnerService.getByRegistration(registration);
        final String imageUrl = registration.getType() == RegistrationType.MARK ? registrationImageUrlService.generateImageUrl(registration.getShabSequenceNumber(), ((MarkRegistration) registration).getMarkType()) : null;
        final var registrationUrl = UriComponentsBuilder.fromUri(applicationUrlProperties.rootUrl())
                                                        .pathSegment(
                                                                "views",
                                                                registration.getType() == RegistrationType.MARK ? "mark-registrations" : "licence-registrations",
                                                                registration.getId().toString()
                                                                    )
                                                        .build().toString();
        return new Output(registration, businessPartner, registration.getStatus(), imageUrl, registrationUrl);
    }
}
