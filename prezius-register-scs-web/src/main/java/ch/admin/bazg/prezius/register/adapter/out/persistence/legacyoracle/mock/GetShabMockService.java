package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetShabPort;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetShabMockService implements GetShabPort {

    @Override
    public List<Shab> findAllById(final List<Long> ids) {
        return List.of();
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return List.of();
    }
}
