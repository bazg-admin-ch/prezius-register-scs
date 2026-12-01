package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarkFrameJpaRepository extends JpaRepository<MarkFrame, UUID> {

    List<MarkFrame> getByLegacySequenceNumberIn(List<Long> legacySequenceNumbers);
    Optional<MarkFrame> getByLegacySequenceNumber(long legacySequenceNumbers);
}
