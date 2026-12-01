package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories;

import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InhaberJnJpaRepository extends JpaRepository<InhaberJn, InhaberJnCompositeKey> {

    @Query("""
                select new ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey(jnNotes, jnDateTime, seqNr)
                from InhaberJn
                where jnDateTime >= :updateDateTime and jnNotes in ('UPDATE NEU ADRESSE', 'UPDATE ALT ADRESSE')
                order by jnDateTime asc""")
    List<InhaberJnCompositeKey> findAllIdsAfterUpdateDateDate(LocalDateTime updateDateTime);
}
