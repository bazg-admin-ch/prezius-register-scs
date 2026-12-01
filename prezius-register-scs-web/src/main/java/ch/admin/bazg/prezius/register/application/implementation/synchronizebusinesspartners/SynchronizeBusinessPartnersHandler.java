package ch.admin.bazg.prezius.register.application.implementation.synchronizebusinesspartners;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SynchronizeBusinessPartnersUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.external.GetBusinessPartnersRemotePort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreOnboardedBusinessPartnersPort;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional
class SynchronizeBusinessPartnersHandler implements SynchronizeBusinessPartnersUseCase {

    private final GetBusinessPartnersRemotePort getBusinessPartnersRemotePort;
    private final StoreOnboardedBusinessPartnersPort storeBusinessPartnersPort;

    @Override
    public void synchronizeOne(final String businessPartnerId) {
        getBusinessPartnersRemotePort.getById(businessPartnerId).ifPresentOrElse(
                storeBusinessPartnersPort::store,
                () -> log.warn("Synchronization failed: Business partner with ID '{}' not found in remote data hub.", businessPartnerId));
    }

    @Override
    public void synchronizeAll() {
        final List<OnboardedBusinessPartner> businessPartners = getBusinessPartnersRemotePort.getAll();

        storeBusinessPartnersPort.storeAll(businessPartners);
    }
}
