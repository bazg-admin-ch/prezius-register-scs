package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GetBewilligungPort {

    Optional<Bewilligung> findById(final BewilligungCompositeKey id);
    List<Bewilligung> findAllById(List<BewilligungCompositeKey> ids);
    List<BewilligungCompositeKey> findAllIdsAfterUpdateDateAndTypIn(LocalDate updateDate, List<Integer> bewilligungsTypes);
}
