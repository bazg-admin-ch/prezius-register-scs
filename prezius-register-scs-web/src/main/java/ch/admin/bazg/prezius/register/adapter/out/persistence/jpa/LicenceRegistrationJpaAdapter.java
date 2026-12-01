package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class LicenceRegistrationJpaAdapter implements GetLicenceRegistrationPort {

    private final LicenceRegistrationJpaRepository registrationJpaRepository;

    @Override
    public Optional<LicenceRegistration> getById(final UUID id) {
        return registrationJpaRepository.findById(id);
    }

    @Override
    public List<LicenceRegistration> getAllByLicenceRegistrationIdAndLicenceType(final UUID licenceRegistrationId, final LicenceType licenceType) {
        return registrationJpaRepository.getAllByLicenceRegistrationIdAndLicenceType(licenceRegistrationId, licenceType);
    }

    @Override
    public List<LicenceRegistration> getAllByShabSequenceNumbers(final List<Long> sequenceNumbers) {
        return registrationJpaRepository.getByShabSequenceNumberIn(sequenceNumbers);
    }

    @Override
    public Optional<LicenceRegistration> getByShabSequenceNumberAndLicenceType(final Long shabSequenceNumber, final LicenceType licenceType) {
        return registrationJpaRepository.getByShabSequenceNumberAndLicenceType(shabSequenceNumber, licenceType);
    }

    @Override
    public List<LicenceRegistration> getByLegacyOwnerIdAndLicenceType(final UUID legacyOwnerId, final List<LicenceType> licenceTypes) {
        return registrationJpaRepository.getByLegacyOwnerIdAndLicenceTypeIn(legacyOwnerId, licenceTypes);
    }

    @Override
    public List<LicenceRegistration> getAll() {
        return registrationJpaRepository.findAll();
    }
}
