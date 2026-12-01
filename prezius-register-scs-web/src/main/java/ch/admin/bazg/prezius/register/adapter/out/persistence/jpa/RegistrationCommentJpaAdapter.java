package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationCommentsPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationCommentPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
class RegistrationCommentJpaAdapter implements StoreRegistrationCommentPort, GetRegistrationCommentsPort {

    private final RegistrationCommentJpaRepository registrationCommentJpaRepository;

    @Override
    public RegistrationComment store(final RegistrationComment registrationComment) {
        return registrationCommentJpaRepository.save(registrationComment);
    }

    @Override
    @TransactionalReadReplica
    public List<RegistrationComment> getCommentsByRegistrationId(final UUID registrationId) {
        return registrationCommentJpaRepository.findByRegistrationId(registrationId);
    }
}
