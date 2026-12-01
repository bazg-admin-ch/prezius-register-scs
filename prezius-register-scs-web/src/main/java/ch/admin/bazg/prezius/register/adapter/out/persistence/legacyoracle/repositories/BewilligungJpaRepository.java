package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BewilligungJpaRepository extends JpaRepository<Bewilligung, BewilligungCompositeKey> {

    @Query("""
                select new ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey(seqNr, typ)
                from Bewilligung
                where dm >= :updateDate and typ in :bewilligungsTypen""")
    List<BewilligungCompositeKey> findAllIdsAfterUpdateDateAndTypIn(LocalDate updateDate, List<Integer> bewilligungsTypen);
}
