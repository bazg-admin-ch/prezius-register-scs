package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.MerkmalJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetMerkmalPort;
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
class MerkmalJpaAdapter implements GetMerkmalPort {

    private final MerkmalJpaRepository merkmalJpaRepository;

    @Override
    public List<Merkmal> findAllById(final List<Long> ids) {
        return merkmalJpaRepository.findAllById(ids);
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return merkmalJpaRepository.findAllIdsAfterUpdateDate(updateDate);
    }
}
