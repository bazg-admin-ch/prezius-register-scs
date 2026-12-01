package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuMerkmalPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetZuMerkmalMockService implements GetZuMerkmalPort {

    @Override
    public List<ZuMerkmal> findAllById(final List<ZuMerkmalCompositeKey> ids) {
        return List.of();
    }

    @Override
    public List<ZuMerkmalCompositeKey> findAllIdsCreatedAfter(final LocalDate createdAt) {
        return List.of();
    }
}
