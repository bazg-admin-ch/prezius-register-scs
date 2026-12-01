package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ShabJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetShabPort;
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
class ShabJpaAdapter implements GetShabPort {

    private final ShabJpaRepository shabJpaRepository;

    @Override
    public List<Shab> findAllById(final List<Long> ids) {
        return shabJpaRepository.findAllById(ids);
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return shabJpaRepository.findAllIdsAfterUpdateDate(updateDate);
    }
}
