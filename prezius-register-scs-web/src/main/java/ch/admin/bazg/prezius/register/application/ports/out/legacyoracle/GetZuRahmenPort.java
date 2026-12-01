package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;

import java.time.LocalDate;
import java.util.List;

public interface GetZuRahmenPort {

    List<ZuRahmen> findAllById(List<ZuRahmenCompositeKey> ids);
    List<ZuRahmenCompositeKey> findAllIdsCreatedAfter(LocalDate updateDate);
}
