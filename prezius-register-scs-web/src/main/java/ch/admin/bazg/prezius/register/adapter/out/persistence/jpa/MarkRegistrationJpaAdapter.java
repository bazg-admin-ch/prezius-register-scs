package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
class MarkRegistrationJpaAdapter implements GetMarkRegistrationPort {

    private final MarkRegistrationJpaRepository registrationJpaRepository;

    @Override
    public Optional<MarkRegistration> getById(final UUID id) {
        return registrationJpaRepository.findById(id);
    }

    @Override
    public List<MarkRegistration> getByShabSequenceNumbers(final List<Long> sequenceNumbers) {
        return registrationJpaRepository.getByShabSequenceNumberIn(sequenceNumbers);
    }

    @Override
    public List<MarkRegistration> getByShabSequenceNumbersWithEagerlyFetchedObjects(final List<Long> sequenceNumbers) {
        return registrationJpaRepository.getByShabSequenceNumberInWithEagerlyFetchedObjects(sequenceNumbers);
    }

    @Override
    public Optional<MarkRegistration> getByShabSequenceNumberAndType(final Long shabSequenceNumber, final MarkType markType) {
        return registrationJpaRepository.getByShabSequenceNumberAndMarkType(shabSequenceNumber, markType);
    }

    @Override
    public List<MarkRegistration> getByLegacyOwnerId(final UUID legacyOwnerId) {
        return registrationJpaRepository.getByLegacyOwnerId(legacyOwnerId);
    }

    @Override
    public List<MarkRegistration> getAll() {
        return registrationJpaRepository.findAll();
    }

    @Override
    public List<MarkRegistration> getAllByLicenceRegistrationId(final UUID licenceRegistrationId) {
        return registrationJpaRepository.getAllByLicenceRegistrationId(licenceRegistrationId);
    }

    @Override
    public List<MarkRegistration> getAllByBusinessPartnerIdAndMarkType(final String businessPartnerId, final MarkType markType) {
        return registrationJpaRepository.getByBusinessPartner_IdAndMarkType(businessPartnerId, markType);
    }
}
