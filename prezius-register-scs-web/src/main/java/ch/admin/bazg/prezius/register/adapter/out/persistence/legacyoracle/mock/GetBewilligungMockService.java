package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetBewilligungPort;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetBewilligungMockService implements GetBewilligungPort {

    @Override
    public Optional<Bewilligung> findById(final BewilligungCompositeKey id) {
        return Optional.empty();
    }

    @Override
    public List<Bewilligung> findAllById(final List<BewilligungCompositeKey> ids) {
        return List.of();
    }

    @Override
    public List<BewilligungCompositeKey> findAllIdsAfterUpdateDateAndTypIn(final LocalDate updateDate, final List<Integer> bewilligungsTypes) {
        return List.of();
    }
}
