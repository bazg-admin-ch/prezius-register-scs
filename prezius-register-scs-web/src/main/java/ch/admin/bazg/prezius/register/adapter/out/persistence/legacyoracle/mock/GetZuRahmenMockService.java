package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuRahmenPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetZuRahmenMockService implements GetZuRahmenPort {

    @Override
    public List<ZuRahmen> findAllById(final List<ZuRahmenCompositeKey> ids) {
        return List.of();
    }

    @Override
    public List<ZuRahmenCompositeKey> findAllIdsCreatedAfter(final LocalDate createdAt) {
        return List.of();
    }
}
