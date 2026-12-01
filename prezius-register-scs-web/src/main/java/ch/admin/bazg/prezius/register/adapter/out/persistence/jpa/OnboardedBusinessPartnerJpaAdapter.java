package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetOnboardedBusinessPartnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreOnboardedBusinessPartnersPort;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional
class OnboardedBusinessPartnerJpaAdapter implements StoreOnboardedBusinessPartnersPort, GetOnboardedBusinessPartnerPort {

    private final OnboardedBusinessPartnerJpaRepository businessPartnerJpaRepository;

    @Override
    public OnboardedBusinessPartner store(final OnboardedBusinessPartner onboardedBusinessPartner) {
        return businessPartnerJpaRepository.save(onboardedBusinessPartner);
    }

    @Override
    public List<OnboardedBusinessPartner> storeAll(final List<OnboardedBusinessPartner> businessPartners) {
        return businessPartnerJpaRepository.saveAll(businessPartners);
    }

    @Override
    @TransactionalReadReplica
    public Optional<OnboardedBusinessPartner> getById(final String id) {
        return businessPartnerJpaRepository.findById(id);
    }

}
