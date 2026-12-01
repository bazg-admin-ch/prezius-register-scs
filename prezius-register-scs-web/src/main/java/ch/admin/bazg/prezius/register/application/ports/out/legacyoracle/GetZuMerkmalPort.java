package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;

import java.time.LocalDate;
import java.util.List;

public interface GetZuMerkmalPort {

    List<ZuMerkmal> findAllById(List<ZuMerkmalCompositeKey> ids);
    List<ZuMerkmalCompositeKey> findAllIdsCreatedAfter(LocalDate createdAt);
}
