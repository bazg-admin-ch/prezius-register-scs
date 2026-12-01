package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.Shab;

import java.time.LocalDate;
import java.util.List;

public interface GetShabPort {

    List<Shab> findAllById(List<Long> ids);
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
