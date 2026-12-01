package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;

public interface StoreMarkFrameToMarkRegistrationPort {

    MarkFrameToMarkRegistration store(MarkFrameToMarkRegistration markFrameToMarkRegistration);
}
