package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LegacyOwnerJpaRepository extends JpaRepository<LegacyOwner, UUID> {

    List<LegacyOwner> getByLegacySequenceNumberIn(List<Long> legacySequenceNumbers);
    Optional<LegacyOwner> getByLegacySequenceNumber(Long legacySequenceNumber);

    Page<LegacyOwner> findAll(Specification<LegacyOwner> spec, Pageable pageable);
}
