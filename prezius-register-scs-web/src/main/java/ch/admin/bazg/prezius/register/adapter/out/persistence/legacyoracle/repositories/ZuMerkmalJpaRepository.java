package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ZuMerkmalJpaRepository extends JpaRepository<ZuMerkmal, ZuMerkmalCompositeKey> {

    @Query("""
                select new ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey(mrkSeqNr, zeiSeqNr, zeiTyp)
                from ZuMerkmal
                where dc >= :createdAt""")
    List<ZuMerkmalCompositeKey> findAllIdsCreatedAfter(LocalDate createdAt);
}
