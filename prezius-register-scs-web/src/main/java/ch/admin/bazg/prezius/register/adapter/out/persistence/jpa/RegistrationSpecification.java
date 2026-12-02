package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner_;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.OnboardedBusinessPartner_;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration_;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor_;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration_;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame_;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration_;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration_;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration_;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class RegistrationSpecification {

    public static Specification<Registration> registeredOnBetween(final LocalDate startDate, final LocalDate endDate) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.between(root.get(Registration_.registeredOn), startDate, endDate);
    }

    public static Specification<Registration> registrationTypeIs(final RegistrationType registrationType) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get(Registration_.type), registrationType);
    }

    public static Specification<Registration> statusIs(final RegistrationStatus status) {
        return (root, query, criteriaBuilder) -> {
            var isActive = criteriaBuilder.and(
                    criteriaBuilder.isNull(root.get(Registration_.deletedOn)),
                    criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get(Registration_.expiresOn)),
                            criteriaBuilder.greaterThan(root.get(Registration_.expiresOn), LocalDate.now()))
                                              );
            return status == RegistrationStatus.ACTIVE ? isActive : criteriaBuilder.not(isActive);
        };
    }

    public static Specification<Registration> ownerLike(final String owner) {
        return (root, query, criteriaBuilder) -> {
            final Join<Registration, LegacyOwner> legacyOwnerJoin = root.join(Registration_.legacyOwner, JoinType.LEFT);
            final Join<Registration, OnboardedBusinessPartner> businessPartnerJoin = root.join(Registration_.businessPartner, JoinType.LEFT);

            final Expression<String> legacySequenceAsString = criteriaBuilder.concat(
                    legacyOwnerJoin.get(LegacyOwner_.legacySequenceNumber).as(String.class),
                    criteriaBuilder.literal("")
                                                                                    );
            final var companyName = businessPartnerJoin.get(OnboardedBusinessPartner_.companyName);
            final var firstName = businessPartnerJoin.get(OnboardedBusinessPartner_.personFirstName);
            final var lastName = businessPartnerJoin.get(OnboardedBusinessPartner_.personLastName);
            final Expression<String> displayName = criteriaBuilder.<String>selectCase()
                    .when(criteriaBuilder.notEqual(criteriaBuilder.trim(companyName), ""), companyName)
                    .when(criteriaBuilder.and(
                                  criteriaBuilder.notEqual(criteriaBuilder.trim(firstName), ""),
                                  criteriaBuilder.notEqual(criteriaBuilder.trim(lastName), "")),
                          criteriaBuilder.concat(criteriaBuilder.concat(firstName, " "), lastName))
                    .otherwise(criteriaBuilder.nullLiteral(String.class));

            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(legacyOwnerJoin.get(LegacyOwner_.name)), wildcardString(owner.toLowerCase())),
                    criteriaBuilder.like(legacySequenceAsString, wildcardString(owner)),
                    criteriaBuilder.like(criteriaBuilder.lower(displayName), wildcardString(owner.toLowerCase())),
                    criteriaBuilder.like(businessPartnerJoin.get(OnboardedBusinessPartner_.id), wildcardString(owner))
                                     );
        };
    }

    public static Specification<Registration> charactersCombinationLike(final String charactersCombination) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                    criteriaBuilder.lower(criteriaBuilder.treat(root, MarkRegistration.class).get(MarkRegistration_.charactersCombination)),
                    wildcardString(charactersCombination.toLowerCase())
                );
    }

    public static Specification<Registration> numbersCombinationLike(final String numbersCombination) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.treat(root, MarkRegistration.class).get(MarkRegistration_.numbersCombination), wildcardString(numbersCombination));
    }

    public static Specification<Registration> markTypesLike(final List<RegistrationDetailType> markTypes) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(markTypes.stream()
                                            .filter(markType -> markType.getType().equals(RegistrationType.MARK))
                                            .map(markType -> criteriaBuilder.equal(criteriaBuilder.treat(root, MarkRegistration.class).get(MarkRegistration_.markType), markType))
                                            .toArray(Predicate[]::new));
    }

    public static Specification<Registration> licenceTypesNotLike(final List<RegistrationDetailType> licenceTypes) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.notEqual(root.get(Registration_.type), RegistrationType.LICENCE),
                criteriaBuilder.not(
                        criteriaBuilder.treat(root, LicenceRegistration.class)
                                       .get(LicenceRegistration_.licenceType)
                                       .in(licenceTypes)
                                   )
                                                                   );
    }

    public static Specification<Registration> licenceTypesLike(final List<RegistrationDetailType> licenceTypes) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(licenceTypes.stream()
                                               .filter(licenceType -> licenceType.getType().equals(RegistrationType.LICENCE))
                                               .map(licenceType -> criteriaBuilder.equal(
                                                       criteriaBuilder.treat(root, LicenceRegistration.class).get(LicenceRegistration_.licenceType), licenceType))
                                               .toArray(Predicate[]::new));
    }

    public static Specification<Registration> markAndLicenceTypesLike(final List<RegistrationDetailType> markAndLicenceTypes) {
        return markTypesLike(markAndLicenceTypes).or(licenceTypesLike(markAndLicenceTypes));
    }

    public static Specification<Registration> registrationDetailTypeIn(final List<RegistrationDetailType> registrationDetailTypes) {
        final List<MarkType> markTypes = registrationDetailTypes.stream()
                                                               .filter(MarkType.class::isInstance)
                                                               .map(MarkType.class::cast)
                                                               .toList();
        final List<LicenceType> licenceTypes = registrationDetailTypes.stream()
                                                                      .filter(LicenceType.class::isInstance)
                                                                      .map(LicenceType.class::cast)
                                                                      .toList();
        return (root, query, criteriaBuilder) -> {
            final List<Predicate> predicates = new ArrayList<>();
            if (!markTypes.isEmpty()) {
                predicates.add(criteriaBuilder.treat(root, MarkRegistration.class).get(MarkRegistration_.markType).in(markTypes));
            }
            if (!licenceTypes.isEmpty()) {
                predicates.add(criteriaBuilder.treat(root, LicenceRegistration.class).get(LicenceRegistration_.licenceType).in(licenceTypes));
            }
            return predicates.isEmpty() ? criteriaBuilder.disjunction() : criteriaBuilder.or(predicates.toArray(Predicate[]::new));
        };
    }

    public static Specification<Registration> markDescriptorIdsIn(final List<UUID> markDescriptorIds) {
        return (root, query, criteriaBuilder) -> {
            if (markDescriptorIds == null || markDescriptorIds.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            final Subquery<Integer> subquery = query.subquery(Integer.class);
            final Root<MarkDescriptorToMarkRegistration> descRoot = subquery.from(MarkDescriptorToMarkRegistration.class);
            subquery.select(criteriaBuilder.literal(1))
                    .where(
                            criteriaBuilder.equal(descRoot.get(MarkDescriptorToMarkRegistration_.markRegistration).get(Registration_.id), root.get(Registration_.id)),
                            descRoot.get(MarkDescriptorToMarkRegistration_.markDescriptor).get(MarkDescriptor_.id).in(markDescriptorIds)
                    );
            return criteriaBuilder.exists(subquery);
        };
    }

    public static Specification<Registration> markDescriptorIdIs(final UUID markDescriptorId) {
        return markDescriptorIdsIn(List.of(markDescriptorId));
    }

    public static Specification<Registration> markFrameIdsIn(final List<UUID> markFrameIds) {
        return (root, query, criteriaBuilder) -> {
            if (markFrameIds == null || markFrameIds.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            final Subquery<Integer> subquery = query.subquery(Integer.class);
            final Root<MarkFrameToMarkRegistration> frameRoot = subquery.from(MarkFrameToMarkRegistration.class);
            subquery.select(criteriaBuilder.literal(1))
                    .where(
                            criteriaBuilder.equal(frameRoot.get(MarkFrameToMarkRegistration_.markRegistration).get(Registration_.id), root.get(Registration_.id)),
                            frameRoot.get(MarkFrameToMarkRegistration_.markFrame).get(MarkFrame_.id).in(markFrameIds)
                    );
            return criteriaBuilder.exists(subquery);
        };
    }

    public static Specification<Registration> markFrameIdIs(final UUID markFrameId) {
        return markFrameIdsIn(List.of(markFrameId));
    }

    static Specification<Registration> businessIdLike(final String businessId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(root.get(Registration_.businessId), wildcardString(businessId));
    }

    static Specification<Registration> businessPartnerIdIs(final String businessPartnerId) {
        return (root, query, criteriaBuilder) -> {
            final Join<Registration, OnboardedBusinessPartner> businessPartnerJoin = root.join(Registration_.businessPartner);
            return criteriaBuilder.equal(businessPartnerJoin.get(OnboardedBusinessPartner_.id), businessPartnerId);
        };
    }

    private static String wildcardString(final String string) {
        return "%" + string + "%";
    }
}
