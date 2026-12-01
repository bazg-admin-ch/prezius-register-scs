package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RegistrationCommentJpaRepository extends JpaRepository<RegistrationComment, UUID> {

    List<RegistrationComment> findByRegistrationId(UUID registrationId);
}
