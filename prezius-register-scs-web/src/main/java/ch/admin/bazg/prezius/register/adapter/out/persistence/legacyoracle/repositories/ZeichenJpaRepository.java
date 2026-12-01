package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ZeichenJpaRepository extends JpaRepository<Zeichen, ZeichenCompositeKey> {

    @Query("""
                select new ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey(seqNr, typ)
                from Zeichen
                where dm >= :updateDate""")
    List<ZeichenCompositeKey> findAllIdsAfterUpdateDate(LocalDate updateDate);
}
