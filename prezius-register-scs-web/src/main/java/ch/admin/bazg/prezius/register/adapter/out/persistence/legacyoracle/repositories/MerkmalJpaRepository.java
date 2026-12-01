package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MerkmalJpaRepository extends JpaRepository<Merkmal, Long> {

    @Query("select seqNr from Merkmal where dm >= :updateDate")
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
