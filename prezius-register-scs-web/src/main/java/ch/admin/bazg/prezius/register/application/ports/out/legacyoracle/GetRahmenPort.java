package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;

import java.time.LocalDate;
import java.util.List;

public interface GetRahmenPort {

    List<Rahmen> findAllById(List<Long> ids);
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
