package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZuMerkmalJpaRepository;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuMerkmalPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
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
class ZuMerkmalJpaAdapter implements GetZuMerkmalPort {

    private final ZuMerkmalJpaRepository zuMerkmalJpaRepository;

    @Override
    public List<ZuMerkmal> findAllById(final List<ZuMerkmalCompositeKey> ids) {
        return zuMerkmalJpaRepository.findAllById(ids);
    }

    @Override
    public List<ZuMerkmalCompositeKey> findAllIdsCreatedAfter(final LocalDate createdAt) {
        return zuMerkmalJpaRepository.findAllIdsCreatedAfter(createdAt);
    }
}
