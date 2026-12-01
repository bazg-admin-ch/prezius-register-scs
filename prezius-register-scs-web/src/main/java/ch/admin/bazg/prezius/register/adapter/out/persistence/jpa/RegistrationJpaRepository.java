package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegistrationJpaRepository extends JpaRepository<Registration, UUID>, JpaSpecificationExecutor<Registration> {

    @Override
    @EntityGraph(attributePaths = {
            "businessPartner",
            "legacyOwner"
    })
    Optional<Registration> findById(UUID uuid);

    @Override
    @EntityGraph(attributePaths = {
            "businessPartner",
            "legacyOwner"
    })
    Page<Registration> findAll(Specification<Registration> spec, Pageable pageable);

    @Query("SELECT r FROM Registration r WHERE EXTRACT(YEAR FROM registeredOn) < :toYearExclusive AND EXTRACT(YEAR FROM registeredOn) >= :fromYearInclusive")
    List<Registration> findAllRegisteredBetweenYears(int fromYearInclusive, int toYearExclusive);

    @Query("SELECT r FROM MarkRegistration r LEFT JOIN FETCH r.businessPartner WHERE r.markType = 'RESPONSIBILITY_MARK' AND r.expiresOn > :today AND r.expiresOn <= :expirationDeadline AND r.deletedOn IS NULL AND r.expirationWarningSentAt IS NULL")
    List<Registration> findActiveExpiringBefore(LocalDate today, LocalDate expirationDeadline);

    @Query("SELECT r FROM MarkRegistration r LEFT JOIN FETCH r.businessPartner WHERE r.markType IN ('RESPONSIBILITY_MARK', 'COLLECTIVE_RESPONSIBILITY_MARK') AND r.expiresOn <= :today AND r.deletedOn IS NULL AND r.expirationNoticeSentAt IS NULL")
    List<Registration> findExpiredNotYetDeactivated(LocalDate today);

    @Query("SELECT r FROM LicenceRegistration r LEFT JOIN FETCH r.businessPartner WHERE r.licenceType IN ('PURCHASE_REGISTRATION', 'MELTERS_LICENCE', 'ASSAYER_LICENCE', 'ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING') AND r.nextSurveillanceDueOn <= :today AND r.deletedOn IS NULL")
    List<Registration> findActiveLicenceRegistrationsDueForSurveillance(LocalDate today);

    @Query("SELECT r FROM Registration r LEFT JOIN FETCH r.businessPartner WHERE r.businessPartner.id = :businessPartnerId AND r.deletedOn IS NULL AND (r.expiresOn IS NULL OR r.expiresOn > CURRENT_DATE)")
    List<Registration> findAllActiveByBusinessPartnerId(String businessPartnerId);

    @Query("SELECT r FROM LicenceRegistration r LEFT JOIN FETCH r.businessPartner WHERE r.licenceType = 'PURCHASE_REGISTRATION' AND r.businessPartner IS NOT NULL AND r.deletedOn IS NULL AND (r.businessPartner.uid IS NULL OR r.businessPartner.uidValidUntil < :today)")
    List<Registration> findActivePurchaseRegistrationsWithInvalidBusinessPartnerUid(LocalDate today);
}
