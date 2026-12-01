package ch.admin.bazg.prezius.register.application.services;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetBusinessPartnerService {

    public BusinessPartner getByRegistration(final Registration registration) {
        return Optional.ofNullable(((BusinessPartner) registration.getBusinessPartner()))
                .orElseGet(registration::getLegacyOwner);
    }
}
