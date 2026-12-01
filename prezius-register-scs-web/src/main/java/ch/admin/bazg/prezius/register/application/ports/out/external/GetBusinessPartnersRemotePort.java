package ch.admin.bazg.prezius.register.application.ports.out.external;


import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;

import java.util.List;
import java.util.Optional;

public interface GetBusinessPartnersRemotePort {

    List<OnboardedBusinessPartner> getAll();

    Optional<OnboardedBusinessPartner> getById(String businessPartnerId);
}
