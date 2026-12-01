package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner_;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration_;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
class LegacyOwnerSpecification {

    public static Specification<LegacyOwner> isUnmatched() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isNull(root.get(LegacyOwner_.matchedBusinessPartner));
    }

    public static Specification<LegacyOwner> nameLike(final String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get(LegacyOwner_.name)), likeString(name));
    }

    public static Specification<LegacyOwner> addressStreetLike(final String addressStreet) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get(LegacyOwner_.addressStreet1)), likeString(addressStreet)),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get(LegacyOwner_.addressStreet2)), likeString(addressStreet)),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get(LegacyOwner_.addressStreet3)), likeString(addressStreet)));
    }

    public static Specification<LegacyOwner> cityLike(final String city) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get(LegacyOwner_.addressCity)), likeString(city));
    }

    public static Specification<LegacyOwner> countryLike(final String country) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(criteriaBuilder.lower(root.get(LegacyOwner_.addressCountry)), likeString(country));
    }

    public static Specification<LegacyOwner> numberLike(final String number) {
        return (root, query, criteriaBuilder) -> {
            final Join<LegacyOwner, Registration> join = criteriaBuilder.treat(root, LegacyOwner.class).join(LegacyOwner_.registrations, JoinType.LEFT);
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.function("text", String.class, root.get(LegacyOwner_.legacySequenceNumber)), likeString(number)),
                    criteriaBuilder.like(criteriaBuilder.lower(join.get(Registration_.businessId)), likeString(number)),
                    criteriaBuilder.like(criteriaBuilder.function("text", String.class, join.get(Registration_.shabSequenceNumber)), likeString(number)));
        };
    }

    private static String likeString(final String string) {
        return "%" + string.toLowerCase() + "%";
    }
}
