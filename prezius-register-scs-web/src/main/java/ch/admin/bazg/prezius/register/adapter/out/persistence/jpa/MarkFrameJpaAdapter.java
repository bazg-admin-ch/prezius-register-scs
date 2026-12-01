package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkFrameToMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkFramePort;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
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
class MarkFrameJpaAdapter implements StoreMarkFramePort, StoreMarkFrameToMarkRegistrationPort, GetMarkFramesPort {

    private final MarkFrameJpaRepository markFrameJpaRepository;
    private final MarkFrameToMarkRegistrationJpaRepository markFrameToMarkRegistrationJpaRepository;

    @Override
    public MarkFrame store(final MarkFrame markFrame) {
        return markFrameJpaRepository.save(markFrame);
    }

    @Override
    public MarkFrameToMarkRegistration store(final MarkFrameToMarkRegistration markFrameToMarkRegistration) {
        return markFrameToMarkRegistrationJpaRepository.save(markFrameToMarkRegistration);
    }

    @Override
    @TransactionalReadReplica
    public List<MarkFrame> getAll() {
        return markFrameJpaRepository.findAll();
    }

    @Override
    public MarkFrame getReferenceById(final UUID id) {
        return markFrameJpaRepository.getReferenceById(id);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MarkFrame> getById(final UUID id) {
        return markFrameJpaRepository.findById(id);
    }

    @Override
    @TransactionalReadReplica
    public List<MarkFrame> getByLegacySequenceNumbers(final List<Long> legacySequenceNumbers) {
        return markFrameJpaRepository.getByLegacySequenceNumberIn(legacySequenceNumbers);
    }

    @Override
    @TransactionalReadReplica
    public Optional<MarkFrame> getByLegacySequenceNumber(final Long legacySequenceNumber) {
        return markFrameJpaRepository.getByLegacySequenceNumber(legacySequenceNumber);
    }
}
