package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberJnPort;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetInhaberJnMockService implements GetInhaberJnPort {

    @Override
    public List<InhaberJn> findAllById(final List<InhaberJnCompositeKey> ids) {
        return List.of();
    }

    @Override
    public List<InhaberJnCompositeKey> findAllIdsAfterUpdateDate(final LocalDateTime updateDateTime) {
        return List.of();
    }
}
