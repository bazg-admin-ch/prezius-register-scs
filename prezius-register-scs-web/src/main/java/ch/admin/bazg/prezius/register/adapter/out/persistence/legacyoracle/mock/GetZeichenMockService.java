package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.mock;

import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@ConditionalOnMissingBean(type = "ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.LegacyOracleDataSourceConfiguration")
class GetZeichenMockService implements GetZeichenPort {

    @Override
    public List<Zeichen> findAllById(final List<ZeichenCompositeKey> ids) {
        return List.of();
    }

    @Override
    public List<ZeichenCompositeKey> findAllIdsAfterUpdateDate(final LocalDate updateDate) {
        return List.of();
    }

    @Override
    public Optional<Zeichen> findById(final ZeichenCompositeKey id) {
        return Optional.empty();
    }
}
