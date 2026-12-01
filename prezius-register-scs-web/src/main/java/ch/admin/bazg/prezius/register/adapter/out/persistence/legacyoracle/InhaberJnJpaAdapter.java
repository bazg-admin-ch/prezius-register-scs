package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.InhaberJnJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberJnPort;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
@ConditionalOnBean(value = LegacyOracleDataSourceConfiguration.class)
class InhaberJnJpaAdapter implements GetInhaberJnPort {

    private final InhaberJnJpaRepository inhaberJnJpaRepository;

    @Override
    public List<InhaberJn> findAllById(final List<InhaberJnCompositeKey> ids) {
        return inhaberJnJpaRepository.findAllById(ids);
    }

    @Override
    public List<InhaberJnCompositeKey> findAllIdsAfterUpdateDate(final LocalDateTime updateDateTime) {
        return inhaberJnJpaRepository.findAllIdsAfterUpdateDateDate(updateDateTime);
    }
}
