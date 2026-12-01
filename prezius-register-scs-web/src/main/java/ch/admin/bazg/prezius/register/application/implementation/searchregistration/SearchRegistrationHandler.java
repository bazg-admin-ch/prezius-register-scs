package ch.admin.bazg.prezius.register.application.implementation.searchregistration;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.SearchRegistrationPort;
import ch.admin.bazg.prezius.register.application.services.GetBusinessPartnerService;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class SearchRegistrationHandler implements SearchRegistrationsUseCase {

    private final SearchRegistrationPort searchRegistrationPort;
    private final GetBusinessPartnerService getBusinessPartnerService;

    @Override
    public Page<Output> search(final Input input) {
        final Page<Registration> resultPage = searchRegistrationPort.search(inputBuilder -> inputBuilder
                .registeredOnStartDate(input.registeredOnStartDate())
                .registeredOnEndDate(input.registeredOnEndDate())
                .registrationStatus(input.registrationStatus())
                .owner(input.owner())
                .charactersCombination(input.charactersCombination())
                .numbersCombination(input.numbersCombination())
                .markDescriptorIds(input.markDescriptorIds())
                .markFrameIds(input.markFrameIds())
                .businessId(input.businessId())
                .markAndLicenceTypes(input.markAndLicenceTypes())
                .businessPartnerId(input.businessPartnerId())
                .sortColumn(input.sortColumn())
                .sortAsc(input.sortAsc())
                .pageIndex(input.pageIndex())
                .pageSize(input.pageSize()));

        return resultPage.map(r -> new Output(
                r,
                getBusinessPartnerService.getByRegistration(r),
                r.getStatus()
        ));
    }

}
