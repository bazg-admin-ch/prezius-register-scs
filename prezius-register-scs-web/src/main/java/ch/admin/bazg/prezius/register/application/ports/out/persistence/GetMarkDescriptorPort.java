package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetMarkDescriptorPort {

    List<MarkDescriptor> getAll();

    Optional<MarkDescriptor> getById(UUID id);

    MarkDescriptor getReferenceById(UUID id);
    List<MarkDescriptor> getByLegacySequenceNumbers(List<Long> legacySequenceNumbers);
    Optional<MarkDescriptor> getByLegacySequenceNumber(Long legacySequenceNumber);
}
