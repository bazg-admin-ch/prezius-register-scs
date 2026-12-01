package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.time.LocalDate;
import java.util.List;

public interface GetRegistrationsWithExpiredBusinessPartnerUidPort {

    List<Registration> findActivePurchaseRegistrationsWithInvalidBusinessPartnerUid(LocalDate today);
}
