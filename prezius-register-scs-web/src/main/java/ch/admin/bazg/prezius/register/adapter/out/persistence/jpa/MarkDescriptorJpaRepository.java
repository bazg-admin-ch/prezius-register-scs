package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarkDescriptorJpaRepository extends JpaRepository<MarkDescriptor, UUID> {

    List<MarkDescriptor> getByLegacySequenceNumberIn(List<Long> legacySequenceNumbers);
    Optional<MarkDescriptor> getByLegacySequenceNumber(long legacySequenceNumbers);
}
