package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.RahmenJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetRahmenPort;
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
class RahmenJpaAdapter implements GetRahmenPort {

    private final RahmenJpaRepository rahmenJpaRepository;

    @Override
    public List<Rahmen> findAllById(final List<Long> ids) {
        return rahmenJpaRepository.findAllById(ids);
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return rahmenJpaRepository.findAllIdsAfterUpdateDate(updateDate);
    }
}
