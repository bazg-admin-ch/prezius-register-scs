package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorToMarkRegistrationPort;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class MarkDescriptorJpaAdapter implements GetMarkDescriptorPort, StoreMarkDescriptorPort, StoreMarkDescriptorToMarkRegistrationPort {

    private final MarkDescriptorJpaRepository markDescriptorJpaRepository;
    private final MarkDescriptorToMarkRegistrationJpaRepository markDescriptorToMarkRegistrationJpaRepository;

    @Override
    @TransactionalReadReplica
    public List<MarkDescriptor> getAll() {
        return markDescriptorJpaRepository.findAll();
    }

    @Override
    public MarkDescriptor getReferenceById(final UUID id) {
        return markDescriptorJpaRepository.getReferenceById(id);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MarkDescriptor> getById(final UUID id) {
        return markDescriptorJpaRepository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public List<MarkDescriptor> getByLegacySequenceNumbers(final List<Long> legacySequenceNumbers) {
        return markDescriptorJpaRepository.getByLegacySequenceNumberIn(legacySequenceNumbers);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MarkDescriptor> getByLegacySequenceNumber(final Long legacySequenceNumber) {
        return markDescriptorJpaRepository.getByLegacySequenceNumber(legacySequenceNumber);
    }

    @Override
    public MarkDescriptor store(final MarkDescriptor markDescriptor) {
        return markDescriptorJpaRepository.save(markDescriptor);
    }

    @Override
    public MarkDescriptorToMarkRegistration store(final MarkDescriptorToMarkRegistration markDescriptorToMarkRegistration) {
        return markDescriptorToMarkRegistrationJpaRepository.save(markDescriptorToMarkRegistration);
    }
}
