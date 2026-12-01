package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;

import java.time.LocalDate;
import java.util.List;

public interface GetInhaberPort {

    List<Inhaber> findAllById(List<Long> ids);
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
