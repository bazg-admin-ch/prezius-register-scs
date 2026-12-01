package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZuRahmenJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuRahmenPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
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
class ZuRahmenJpaAdapter implements GetZuRahmenPort {

    private final ZuRahmenJpaRepository zuRahmenJpaRepository;

    @Override
    public List<ZuRahmen> findAllById(final List<ZuRahmenCompositeKey> ids) {
        return zuRahmenJpaRepository.findAllById(ids);
    }

    @Override
    public List<ZuRahmenCompositeKey> findAllIdsCreatedAfter(final LocalDate createdAt) {
        return zuRahmenJpaRepository.findAllIdsCreatedAfter(createdAt);
    }
}
