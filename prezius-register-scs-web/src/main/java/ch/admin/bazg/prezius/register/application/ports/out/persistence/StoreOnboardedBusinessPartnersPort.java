package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;

import java.util.List;

public interface StoreOnboardedBusinessPartnersPort {

    OnboardedBusinessPartner store(OnboardedBusinessPartner businessPartner);

    List<OnboardedBusinessPartner> storeAll(List<OnboardedBusinessPartner> businessPartners);
}
