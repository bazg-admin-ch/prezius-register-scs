package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetExpiringRegistrationsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetEligibleBusinessPartnerIdsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationsWithExpiredBusinessPartnerUidPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetSurveillanceDueRegistrationsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.SearchRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.UnaryOperator;

@Component
@RequiredArgsConstructor
@Transactional
class RegistrationJpaAdapter implements StoreRegistrationPort, GetRegistrationPort, SearchRegistrationPort, GetExpiringRegistrationsPort, GetSurveillanceDueRegistrationsPort, GetRegistrationsWithExpiredBusinessPartnerUidPort, GetEligibleBusinessPartnerIdsPort {

    private final RegistrationJpaRepository registrationJpaRepository;

    @Override
    public Registration store(final Registration registration) {
        return registrationJpaRepository.save(registration);
    }

    @Override
    public Registration storeAndFlush(final Registration registration) {
        return registrationJpaRepository.saveAndFlush(registration);
    }

    @Override
    @TransactionalReadReplica
    public Optional<Registration> getById(final UUID id) {
        return registrationJpaRepository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> getAll() {
        return registrationJpaRepository.findAll();
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> getAllById(final Collection<UUID> ids) {
        return registrationJpaRepository.findAllById(ids);
    }

    @Override
    @TransactionalReadReplica
    public List<String> getEligibleBusinessPartnerIds(final List<RegistrationDetailType> registrationDetailTypes) {
        final Specification<Registration> specification = RegistrationSpecification.statusIs(RegistrationStatus.ACTIVE)
                                                                                      .and(RegistrationSpecification.registrationDetailTypeIn(registrationDetailTypes));
        return registrationJpaRepository.findAll(specification).stream()
                                        .map(Registration::getBusinessPartner)
                                        .filter(Objects::nonNull)
                                        .map(businessPartner -> businessPartner.getId())
                                        .distinct()
                                        .toList();
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> findAllRegisteredBetweenYears(final int fromYearInclusive, final int toYearExclusive) {
        return registrationJpaRepository.findAllRegisteredBetweenYears(fromYearInclusive, toYearExclusive);
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> findActiveExpiringBefore(final LocalDate expirationDeadline) {
        return registrationJpaRepository.findActiveExpiringBefore(LocalDate.now(), expirationDeadline);
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> findExpiredNotYetDeactivated(final LocalDate today) {
        return registrationJpaRepository.findExpiredNotYetDeactivated(today);
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> findActiveLicenceRegistrationsDueForSurveillance(final LocalDate today) {
        return registrationJpaRepository.findActiveLicenceRegistrationsDueForSurveillance(today);
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> findAllActiveByBusinessPartnerId(final String businessPartnerId) {
        return registrationJpaRepository.findAllActiveByBusinessPartnerId(businessPartnerId);
    }

    @Override
    @TransactionalReadReplica
    public List<Registration> findActivePurchaseRegistrationsWithInvalidBusinessPartnerUid(final LocalDate today) {
        return registrationJpaRepository.findActivePurchaseRegistrationsWithInvalidBusinessPartnerUid(today);
    }

    @Override
    @TransactionalReadReplica
    public Page<Registration> search(final UnaryOperator<SearchRegistrationPort.Input.InputBuilder> searchInput) {
        final var input = searchInput.apply(SearchRegistrationPort.Input.builder()).build();
        final var specification = registrationSpecification(input);
        final Pageable pageable = registrationPageable(input);
        return registrationJpaRepository.findAll(specification, pageable);
    }

    private Specification<Registration> registrationSpecification(final SearchRegistrationPort.Input input) {
        Specification<Registration> specification = Specification.unrestricted();

        if (input.registeredOnStartDate() != null || input.registeredOnEndDate() != null) {
            final LocalDate registeredOnStartDate = input.registeredOnStartDate() != null
                    ? input.registeredOnStartDate()
                    : LocalDate.of(1, 1, 1);
            final LocalDate registeredOnEndDate = input.registeredOnEndDate() != null
                    ? input.registeredOnEndDate().plusDays(1)
                    : LocalDate.of(9999, 12, 31);
            specification = specification.and(RegistrationSpecification.registeredOnBetween(registeredOnStartDate, registeredOnEndDate));
        }

        specification = addCondition(specification, input.registrationType(), RegistrationSpecification::registrationTypeIs);
        specification = addCondition(specification, input.registrationStatus(), RegistrationSpecification::statusIs);
        specification = addCondition(specification, input.owner(), RegistrationSpecification::ownerLike);
        specification = addCondition(specification, input.charactersCombination(), RegistrationSpecification::charactersCombinationLike);
        specification = addCondition(specification, input.numbersCombination(), RegistrationSpecification::numbersCombinationLike);
        specification = addCondition(specification, input.markDescriptorIds(), RegistrationSpecification::markDescriptorIdsIn);
        specification = addCondition(specification, input.markFrameIds(), RegistrationSpecification::markFrameIdsIn);
        specification = addCondition(specification, input.businessId(), RegistrationSpecification::businessIdLike);
        specification = addCondition(specification, input.markAndLicenceTypes(), RegistrationSpecification::markAndLicenceTypesLike);
        specification = addCondition(specification, input.businessPartnerId(), RegistrationSpecification::businessPartnerIdIs);
        if (!FeatureFlags.MARSCHA_4388_SYNC_LICENCE_TYPES.isActive()) {
            specification = addCondition(specification, List.of(LicenceType.PURCHASE_REGISTRATION, LicenceType.PURCHASE_LICENCE, LicenceType.ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING), RegistrationSpecification::licenceTypesNotLike);
        }

        return specification;
    }

    private <T> Specification<Registration> addCondition(final Specification<Registration> currentSpec, final T value, final Function<T, Specification<Registration>> specFunction) {
        if (value != null && (!(value instanceof Collection<?>) || !((Collection<?>) value).isEmpty())) {
            return currentSpec.and(specFunction.apply(value));
        }
        return currentSpec;
    }

    private Pageable registrationPageable(final SearchRegistrationPort.Input input) {
        if (input.sortColumn() == null) {
            return PageRequest.of(input.pageIndex(), input.pageSize(), Sort.by("registeredOn").descending());
        } else {
            return PageRequest.of(input.pageIndex(), input.pageSize(), input.sortAsc() ? Sort.by(input.sortColumn()).ascending() : Sort.by(input.sortColumn()).descending());
        }
    }
}
