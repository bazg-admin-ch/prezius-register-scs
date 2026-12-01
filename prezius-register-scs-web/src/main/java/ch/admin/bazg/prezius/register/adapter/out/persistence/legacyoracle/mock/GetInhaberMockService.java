package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberPort;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetInhaberMockService implements GetInhaberPort {

    @Override
    public List<Inhaber> findAllById(final List<Long> ids) {
        return List.of();
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return List.of();
    }
}
