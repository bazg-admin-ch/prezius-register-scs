package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;

import java.util.Optional;

public interface GetOnboardedBusinessPartnerPort {

    Optional<OnboardedBusinessPartner> getById(String id);
}
