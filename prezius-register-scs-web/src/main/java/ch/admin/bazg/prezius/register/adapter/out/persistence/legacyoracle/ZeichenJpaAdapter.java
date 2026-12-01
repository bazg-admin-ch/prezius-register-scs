package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZeichenJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;
import ch.admin.bit.jeap.db.tx.TransactionalReadReplica;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@TransactionalReadReplica
@ConditionalOnBean(value = LegacyOracleDataSourceConfiguration.class)
class ZeichenJpaAdapter implements GetZeichenPort {

    private final ZeichenJpaRepository zeichenJpaRepository;

    @Override
    public List<Zeichen> findAllById(final List<ZeichenCompositeKey> ids) {
        return zeichenJpaRepository.findAllById(ids);
    }

    @Override
    public List<ZeichenCompositeKey> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return zeichenJpaRepository.findAllIdsAfterUpdateDate(updateDate);
    }

    @Override
    public Optional<Zeichen> findById(final ZeichenCompositeKey id) {
        return zeichenJpaRepository.findById(id);
    }
}
