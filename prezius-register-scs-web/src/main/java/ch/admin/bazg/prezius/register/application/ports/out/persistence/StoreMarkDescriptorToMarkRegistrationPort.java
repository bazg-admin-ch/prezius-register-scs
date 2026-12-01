package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;

public interface StoreMarkDescriptorToMarkRegistrationPort {

    MarkDescriptorToMarkRegistration store(MarkDescriptorToMarkRegistration markDescriptorToMarkRegistration);
}
