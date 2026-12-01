package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetMarkFramesPort {

    List<MarkFrame> getAll();

    Optional<MarkFrame> getById(UUID id);

    MarkFrame getReferenceById(UUID id);

    List<MarkFrame> getByLegacySequenceNumbers(List<Long> legacySequenceNumbers);
    
    Optional<MarkFrame> getByLegacySequenceNumber(Long legacySequenceNumber);
}
