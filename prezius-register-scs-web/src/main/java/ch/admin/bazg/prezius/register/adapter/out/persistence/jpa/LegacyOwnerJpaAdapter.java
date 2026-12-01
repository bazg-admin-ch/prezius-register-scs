package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.SearchLegacyOwnersPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyOwnerPort;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
@Transactional
class LegacyOwnerJpaAdapter implements StoreLegacyOwnerPort, GetLegacyOwnerPort, SearchLegacyOwnersPort {

    private final LegacyOwnerJpaRepository legacyOwnerJpaRepository;

    @Override
    public LegacyOwner store(final LegacyOwner legacyOwner) {
        return legacyOwnerJpaRepository.save(legacyOwner);
    }


    @Override
    @TransactionalReadReplica
    public List<LegacyOwner> getAllByLegacySequenceNumbers(final List<Long> legacySequenceNumbers) {
        return legacyOwnerJpaRepository.getByLegacySequenceNumberIn(legacySequenceNumbers);
    }

    @Override
    @TransactionalReadReplica
    public Optional<LegacyOwner> getByLegacySequenceNumber(final Long legacySequenceNumber) {
        return legacyOwnerJpaRepository.getByLegacySequenceNumber(legacySequenceNumber);
    }

    @Override
    @TransactionalReadReplica
    public Optional<LegacyOwner> getById(final UUID legacyOwnerId) {
        return legacyOwnerJpaRepository.findById(legacyOwnerId);
    }

    @Override
    @TransactionalReadReplica
    @SuppressWarnings("java:S2230")
    public Page<LegacyOwner> search(final Function<Input.InputBuilder, Input.InputBuilder> searchInput) {
        final var input = searchInput.apply(SearchLegacyOwnersPort.Input.builder()).build();
        final var specification = legacyOwnerSpecification(input);
        final Pageable pageable = legacyOwnerPageable(input);
        return legacyOwnerJpaRepository.findAll(specification, pageable);
    }

    private Specification<LegacyOwner> legacyOwnerSpecification(final SearchLegacyOwnersPort.Input input) {
        Specification<LegacyOwner> specification = input.unmatched() ? Specification.where(LegacyOwnerSpecification.isUnmatched()) : Specification.unrestricted();
        specification = addCondition(specification, input.name(), LegacyOwnerSpecification::nameLike);
        specification = addCondition(specification, input.addressStreet(), LegacyOwnerSpecification::addressStreetLike);
        specification = addCondition(specification, input.city(), LegacyOwnerSpecification::cityLike);
        specification = addCondition(specification, input.country(), LegacyOwnerSpecification::countryLike);
        specification = addCondition(specification, input.number(), LegacyOwnerSpecification::numberLike);
        return specification;
    }

    private <T> Specification<LegacyOwner> addCondition(final Specification<LegacyOwner> currentSpec, final T value, final Function<T, Specification<LegacyOwner>> specFunction) {
        if(value != null) {
            return currentSpec.and(specFunction.apply(value));
        }
        return currentSpec;
    }

    private Pageable legacyOwnerPageable(final SearchLegacyOwnersPort.Input input) {
        return PageRequest.of(input.pageIndex(), input.pageSize(), Sort.by("legacySequenceNumber").descending());
    }
}
