package ch.admin.bazg.prezius.register.application.ports.out;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.util.List;

public interface SendRegistrationSurveillanceDueEventPort {

    void sendRegistrationSurveillanceDueEvent(Registration triggeringRegistration, List<Registration> businessPartnerRegistrations);
}
