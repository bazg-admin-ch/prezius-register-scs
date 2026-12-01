package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;

public interface StoreMarkDescriptorPort {

    MarkDescriptor store(MarkDescriptor markDescriptor);
}
