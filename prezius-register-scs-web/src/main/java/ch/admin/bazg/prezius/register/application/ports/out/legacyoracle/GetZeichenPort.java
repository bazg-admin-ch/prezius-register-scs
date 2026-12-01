package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GetZeichenPort {

    List<Zeichen> findAllById(List<ZeichenCompositeKey> ids);
    List<ZeichenCompositeKey> findAllIdsAfterUpdateDate(LocalDate updateDate);
    Optional<Zeichen> findById(ZeichenCompositeKey id);
}
