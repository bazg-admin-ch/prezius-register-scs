package ch.admin.bazg.prezius.register.application.ports.out.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;

import java.time.LocalDate;
import java.util.List;

public interface GetMerkmalPort {

    List<Merkmal> findAllById(List<Long> ids);
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
