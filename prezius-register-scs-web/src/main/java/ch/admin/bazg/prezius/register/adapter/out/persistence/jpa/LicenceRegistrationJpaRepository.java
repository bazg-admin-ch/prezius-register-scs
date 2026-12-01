package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LicenceRegistrationJpaRepository extends JpaRepository<LicenceRegistration, UUID> {

    @Override
    @EntityGraph(attributePaths = {
            "businessPartner",
            "legacyOwner"
    })
    Optional<LicenceRegistration> findById(UUID uuid);

    List<LicenceRegistration> getAllByLicenceRegistrationIdAndLicenceType(UUID licenceRegistrationId, LicenceType licenceType);

    Optional<LicenceRegistration> getByShabSequenceNumber(long shabSequenceNumber);
    List<LicenceRegistration> getByShabSequenceNumberIn(List<Long> shabSequenceNumbers);
    Optional<LicenceRegistration> getByShabSequenceNumberAndLicenceType(Long shabSequenceNumber, LicenceType licenceType);
    List<LicenceRegistration> getByLegacyOwnerIdAndLicenceTypeIn(UUID legacyOwnerId, List<LicenceType> licenceType);
}
