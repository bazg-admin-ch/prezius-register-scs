package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetRahmenPort;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetRahmenMockService implements GetRahmenPort {

    @Override
    public List<Rahmen> findAllById(final List<Long> ids) {
        return List.of();
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return List.of();
    }
}
