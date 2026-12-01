package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetMerkmalPort;
import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetMerkmalMockService implements GetMerkmalPort {
    
    @Override
    public List<Merkmal> findAllById(final List<Long> ids) {
        return List.of();
    }

    @Override
    public List<Long> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return List.of();
    }
}
