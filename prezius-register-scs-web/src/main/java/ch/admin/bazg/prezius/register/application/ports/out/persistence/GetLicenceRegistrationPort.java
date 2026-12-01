package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetLicenceRegistrationPort {

    Optional<LicenceRegistration> getById(UUID id);

    List<LicenceRegistration> getAllByLicenceRegistrationIdAndLicenceType(UUID licenceRegistrationId, LicenceType licenceType);

    List<LicenceRegistration> getAllByShabSequenceNumbers(List<Long> sequenceNumbers);

    Optional<LicenceRegistration> getByShabSequenceNumberAndLicenceType(Long shabSequenceNumber, LicenceType licenceType);

    List<LicenceRegistration> getByLegacyOwnerIdAndLicenceType(UUID legacyOwnerId, List<LicenceType> licenceTypes);

    List<LicenceRegistration> getAll();
}
