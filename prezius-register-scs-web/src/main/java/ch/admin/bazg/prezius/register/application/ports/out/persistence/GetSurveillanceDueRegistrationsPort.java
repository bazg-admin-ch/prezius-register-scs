package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.time.LocalDate;
import java.util.List;

public interface GetSurveillanceDueRegistrationsPort {

    List<Registration> findActiveLicenceRegistrationsDueForSurveillance(LocalDate today);

    List<Registration> findAllActiveByBusinessPartnerId(String businessPartnerId);
}
