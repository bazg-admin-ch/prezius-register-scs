package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InhaberJpaRepository extends JpaRepository<Inhaber, Long> {

    @Query("""
                select seqNr
                from Inhaber
                where dm >= :updateDate""")
    List<Long> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
