package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.BewilligungJpaRepository;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetBewilligungPort;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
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
class BewilligungJpaAdapter implements GetBewilligungPort {

    private final BewilligungJpaRepository bewilligungJpaRepository;

    @Override
    public Optional<Bewilligung> findById(final BewilligungCompositeKey id) {
        return bewilligungJpaRepository.findById(id);
    }

    @Override
    public List<Bewilligung> findAllById(final List<BewilligungCompositeKey> ids) {
        return bewilligungJpaRepository.findAllById(ids);
    }

    @Override
    public List<BewilligungCompositeKey> findAllIdsAfterUpdateDateAndTypIn(final LocalDate updateDate, final List<Integer> bewilligungsTypen) {
        return bewilligungJpaRepository.findAllIdsAfterUpdateDateAndTypIn(updateDate, bewilligungsTypen);
    }
}
