package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetLegacyOwnerPort {

    List<LegacyOwner> getAllByLegacySequenceNumbers(List<Long> legacySequenceNumbers);
    Optional<LegacyOwner> getByLegacySequenceNumber(Long legacySequenceNumber);
    Optional<LegacyOwner> getById(UUID legacyOwnerId);
}
