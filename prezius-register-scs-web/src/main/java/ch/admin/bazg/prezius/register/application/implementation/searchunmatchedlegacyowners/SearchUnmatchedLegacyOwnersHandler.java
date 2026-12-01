package ch.admin.bazg.prezius.register.application.implementation.searchunmatchedlegacyowners;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.SearchUnmatchedLegacyOwnersUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.SearchLegacyOwnersPort;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class SearchUnmatchedLegacyOwnersHandler implements SearchUnmatchedLegacyOwnersUseCase {

    private final SearchLegacyOwnersPort searchLegacyOwnersPort;

    @Override
    public Page<LegacyOwner> search(final Input input) {
        return searchLegacyOwnersPort.search(inputBuilder -> inputBuilder
                        .name(input.name())
                        .addressStreet(input.addressStreet())
                        .city(input.city())
                        .country(input.country())
                        .number(input.number())
                        .unmatched(true) // this handler is for unmatched only
                        .pageIndex(input.pageIndex())
                        .pageSize(input.pageSize()));
    }
}
