package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.time.LocalDate;
import java.util.List;

public interface GetExpiringRegistrationsPort {

    List<Registration> findActiveExpiringBefore(LocalDate expirationDeadline);

    List<Registration> findExpiredNotYetDeactivated(LocalDate today);
}
