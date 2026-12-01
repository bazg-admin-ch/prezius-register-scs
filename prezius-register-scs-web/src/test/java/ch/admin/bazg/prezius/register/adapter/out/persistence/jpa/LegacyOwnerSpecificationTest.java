package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner_;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration_;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.ListJoin;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyOwnerSpecificationTest {

    @Test
    void whenNumberFilterGiven_thenNumberSpecificationReturned() {
        // arrange
        final Specification<LegacyOwner> specification = LegacyOwnerSpecification.numberLike("abc");

        final Root<LegacyOwner> root = mock();
        final CriteriaBuilder criteriaBuilder = mock();
        final CriteriaQuery<?> criteriaQuery = mock();
        final ListJoin<LegacyOwner, Registration> join = mock();

        when(criteriaBuilder.treat(root, LegacyOwner.class)).thenReturn(root);
        when(root.join(LegacyOwner_.registrations, JoinType.LEFT)).thenReturn(join);
        when(root.get(LegacyOwner_.legacySequenceNumber)).thenReturn(mock());
        when(join.get(Registration_.businessId)).thenReturn(mock());
        when(join.get(Registration_.shabSequenceNumber)).thenReturn(mock());
        when(criteriaBuilder.function(anyString(), eq(String.class), any(Expression.class)))
                .thenReturn(mock());
        when(criteriaBuilder.lower(any())).thenReturn(mock());
        when(criteriaBuilder.like(any(), anyString())).thenReturn(mock());
        when(criteriaBuilder.or(any(), any(), any())).thenReturn(mock());

        // act
        specification.toPredicate(root, criteriaQuery, criteriaBuilder);

        // assert
        verify(root).join(LegacyOwner_.registrations, JoinType.LEFT);
        verify(criteriaBuilder, times(2)).function(eq("text"), eq(String.class), any());
        verify(criteriaBuilder).lower(any());
        verify(criteriaBuilder, times(3)).like(any(), eq("%abc%"));
        verify(criteriaBuilder).or(any(), any(), any());
    }

}