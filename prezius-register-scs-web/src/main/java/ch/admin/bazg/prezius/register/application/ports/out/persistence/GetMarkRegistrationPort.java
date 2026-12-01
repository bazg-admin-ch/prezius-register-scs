package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetMarkRegistrationPort {

    Optional<MarkRegistration> getById(UUID id);

    List<MarkRegistration> getByShabSequenceNumbers(List<Long> sequenceNumbers);

    List<MarkRegistration> getByShabSequenceNumbersWithEagerlyFetchedObjects(List<Long> legacySequenceNumbers);

    Optional<MarkRegistration> getByShabSequenceNumberAndType(Long legacySequenceNumber, MarkType markType);

    List<MarkRegistration> getByLegacyOwnerId(UUID legacyOwnerId);

    List<MarkRegistration> getAll();

    List<MarkRegistration> getAllByLicenceRegistrationId(UUID licenceRegistrationId);

    List<MarkRegistration> getAllByBusinessPartnerIdAndMarkType(String businessPartnerId, MarkType markType);
}
