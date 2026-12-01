package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ZuRahmenJpaRepository extends JpaRepository<ZuRahmen, ZuRahmenCompositeKey> {

    @Query("""
                select new ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey(ramSeqNr, zeiSeqNr, zeiTyp)
                from ZuRahmen
                where dc >= :createdAt""")
    List<ZuRahmenCompositeKey> findAllIdsCreatedAfter(LocalDate createdAt);
}
