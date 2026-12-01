package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShabJpaRepository extends JpaRepository<Shab, Long> {

    @Query("select seqNr from Shab where dm >= :updateDate and shabDat is not null and publArt in ('1', '2', '3', '5')")
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
