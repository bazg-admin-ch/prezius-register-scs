package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RahmenJpaRepository extends JpaRepository<Rahmen, Long> {

    @Query("select seqNr from Rahmen where dm >= :updateDate")
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
