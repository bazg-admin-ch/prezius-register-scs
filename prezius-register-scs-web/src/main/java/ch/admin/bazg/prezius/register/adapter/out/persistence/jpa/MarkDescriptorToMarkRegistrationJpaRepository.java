package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistrationId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarkDescriptorToMarkRegistrationJpaRepository extends JpaRepository<MarkDescriptorToMarkRegistration, MarkDescriptorToMarkRegistrationId> {

    @EntityGraph(attributePaths = {"markRegistration", "markDescriptor"})
    @Query("SELECT m FROM MarkDescriptorToMarkRegistration m")
    List<MarkDescriptorToMarkRegistration> getAllWithEagerlyFetchedObjects();
}
