package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistrationId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarkFrameToMarkRegistrationJpaRepository extends JpaRepository<MarkFrameToMarkRegistration, MarkFrameToMarkRegistrationId> {

    @EntityGraph(attributePaths = {"markRegistration", "markFrame"})
    @Query("SELECT m FROM MarkFrameToMarkRegistration m")
    List<MarkFrameToMarkRegistration> getAllWithEagerlyFetchedObjects();
}
