package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;

import java.time.LocalDateTime;
import java.util.List;

public interface GetInhaberJnPort {

    List<InhaberJn> findAllById(List<InhaberJnCompositeKey> ids);
    List<InhaberJnCompositeKey> findAllIdsAfterUpdateDate(LocalDateTime updateDateTime);
}
