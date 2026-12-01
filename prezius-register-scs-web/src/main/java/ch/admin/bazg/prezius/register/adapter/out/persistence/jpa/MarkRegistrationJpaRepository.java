package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MarkRegistrationJpaRepository extends JpaRepository<MarkRegistration, UUID> {

    @NotNull
    @Override
    @EntityGraph(attributePaths = {
            "markDescriptorToMarkRegistrationSet",
            "markDescriptorToMarkRegistrationSet.markDescriptor",
            "markFrameToMarkRegistrationSet",
            "markFrameToMarkRegistrationSet.markFrame",
            "businessPartner",
            "legacyOwner"
    })
    Optional<MarkRegistration> findById(@NotNull UUID id);

    @EntityGraph(attributePaths = {"licenceRegistration", "markFrameToMarkRegistrationSet", "markDescriptorToMarkRegistrationSet"})
    @Query("SELECT m FROM MarkRegistration m WHERE m.shabSequenceNumber = :shabSequenceNumber")
    Optional<MarkRegistration> getByShabSequenceNumberWithEagerlyFetchedObjects(long shabSequenceNumber);

    @EntityGraph(attributePaths = {"licenceRegistration", "markFrameToMarkRegistrationSet.markFrame", "markDescriptorToMarkRegistrationSet.markDescriptor"})
    @Query("SELECT m FROM MarkRegistration m WHERE m.shabSequenceNumber IN :shabSequenceNumbers")
    List<MarkRegistration> getByShabSequenceNumberInWithEagerlyFetchedObjects(List<Long> shabSequenceNumbers);

    List<MarkRegistration> getByShabSequenceNumberIn(List<Long> shabSequenceNumbers);
    Optional<MarkRegistration> getByShabSequenceNumberAndMarkType(long shabSequenceNumber, MarkType markType);
    List<MarkRegistration> getByLegacyOwnerId(UUID legacyOwnerId);
    List<MarkRegistration> getAllByLicenceRegistrationId(UUID licenceRegistrationId);
    List<MarkRegistration> getByBusinessPartner_IdAndMarkType(String businessPartnerId, MarkType markType);
}
