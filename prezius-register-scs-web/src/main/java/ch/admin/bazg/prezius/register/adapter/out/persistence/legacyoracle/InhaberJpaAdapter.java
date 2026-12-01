package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.InhaberJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberPort;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
@ConditionalOnBean(value = LegacyOracleDataSourceConfiguration.class)
class InhaberJpaAdapter implements GetInhaberPort {

    private final InhaberJpaRepository inhaberJpaRepository;

    @Override
    public List<Inhaber> findAllById(final List<Long> ids) {
        return inhaberJpaRepository.findAllById(ids);
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return inhaberJpaRepository.findAllIdsAfterUpdateDate(updateDate);
    }
}
