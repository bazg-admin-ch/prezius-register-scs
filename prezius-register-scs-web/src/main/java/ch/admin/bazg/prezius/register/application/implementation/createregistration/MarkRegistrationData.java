package ch.admin.bazg.prezius.register.application.implementation.createregistration;

import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.valueobjects.MarkImageFile;

import java.util.List;
import java.util.stream.Collectors;

record MarkRegistrationData(String charactersCombination, String numbersCombination,
                            List<MarkFrame> frames, List<MarkDescriptor> descriptors, MarkImageFile image) {

    void applyTo(final MarkRegistration registration) {
        registration.updateAttributes(charactersCombination, numbersCombination,
                frames.stream().map(frame -> MarkFrameToMarkRegistration.createNew(frame, registration)).collect(Collectors.toSet()),
                descriptors.stream().map(descriptor -> MarkDescriptorToMarkRegistration.createNew(descriptor, registration)).collect(Collectors.toSet()));
    }
}
