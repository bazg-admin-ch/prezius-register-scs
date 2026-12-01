package ch.admin.bazg.prezius.register.application.ports.in.query;

import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.BusinessPartner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationStatus;

import java.util.UUID;

public interface GetRegistrationQuery {

    Output get(UUID id);

    record Output(Registration registration, BusinessPartner businessPartner, RegistrationStatus registrationStatus, String imageUrl, String registrationUrl) {}
}
