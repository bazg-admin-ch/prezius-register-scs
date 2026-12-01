package ch.admin.bazg.prezius.register.application.implementation.updatemarkattributes;

import ch.admin.bazg.prezius.common.exceptions.PreziusValidationException;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.UpdateMarkAttributesUseCase;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UpdateMarkAttributesHandlerIT extends ITBase {

    @Autowired
    private UpdateMarkAttributesUseCase handlerUnderTest;

    @Test
    void whenNoAttributesExist_thenStoresAllAttributes() {
        final MarkRegistration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final MarkFrame frame = storageHelper.store(MarkFrameGenerator.generate());
        final MarkDescriptor descriptor = storageHelper.store(MarkDescriptorGenerator.generate());

        handlerUnderTest.update(new UpdateMarkAttributesUseCase.Input(
                registration.getId(), "DEF", "456", List.of(frame.getId()), List.of(descriptor.getId())));

        final MarkRegistration persisted = markRegistrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(persisted.getCharactersCombination()).isEqualTo("DEF");
        assertThat(persisted.getNumbersCombination()).isEqualTo("456");
        assertThat(storedFrameIds()).containsExactly(frame.getId());
        assertThat(storedDescriptorIds()).containsExactly(descriptor.getId());
    }

    @Test
    void whenAttributesExist_thenReplacesThemWithRequestedValues() {
        final MarkRegistration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final MarkFrame existingFrame = storageHelper.store(MarkFrameGenerator.generate());
        final MarkFrame requestedFrame = storageHelper.store(MarkFrameGenerator.generate());
        final MarkDescriptor existingDescriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        final MarkDescriptor requestedDescriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        storageHelper.store(MarkFrameToMarkRegistration.createNew(existingFrame, registration));
        storageHelper.store(MarkDescriptorToMarkRegistration.createNew(existingDescriptor, registration));

        handlerUnderTest.update(new UpdateMarkAttributesUseCase.Input(
                registration.getId(), "DEF", "456", List.of(requestedFrame.getId()), List.of(requestedDescriptor.getId())));

        final MarkRegistration persisted = markRegistrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(persisted.getCharactersCombination()).isEqualTo("DEF");
        assertThat(persisted.getNumbersCombination()).isEqualTo("456");
        assertThat(storedFrameIds()).containsExactly(requestedFrame.getId());
        assertThat(storedDescriptorIds()).containsExactly(requestedDescriptor.getId());
    }

    @Test
    void whenEmptyValuesAreRequested_thenClearsAllAttributes() {
        final MarkRegistration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final MarkFrame frame = storageHelper.store(MarkFrameGenerator.generate());
        final MarkDescriptor descriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        storageHelper.store(MarkFrameToMarkRegistration.createNew(frame, registration));
        storageHelper.store(MarkDescriptorToMarkRegistration.createNew(descriptor, registration));

        handlerUnderTest.update(new UpdateMarkAttributesUseCase.Input(
                registration.getId(), null, null, List.of(), List.of()));

        final MarkRegistration persisted = markRegistrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(persisted.getCharactersCombination()).isNull();
        assertThat(persisted.getNumbersCombination()).isNull();
        assertThat(storedFrameIds()).isEmpty();
        assertThat(storedDescriptorIds()).isEmpty();
    }

    @Test
    void whenFrameIsUnknown_thenThrowsValidationExceptionAndRollsBack() {
        final MarkRegistration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final MarkFrame existingFrame = storageHelper.store(MarkFrameGenerator.generate());
        storageHelper.store(MarkFrameToMarkRegistration.createNew(existingFrame, registration));

        assertThatThrownBy(() -> handlerUnderTest.update(new UpdateMarkAttributesUseCase.Input(
                registration.getId(), "DEF", "456", List.of(UUID.randomUUID()), List.of())))
                .isInstanceOf(PreziusValidationException.class);

        final MarkRegistration persisted = markRegistrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(persisted.getCharactersCombination()).isEqualTo(registration.getCharactersCombination());
        assertThat(persisted.getNumbersCombination()).isEqualTo(registration.getNumbersCombination());
        assertThat(storedFrameIds()).containsExactly(existingFrame.getId());
    }

    @Test
    void whenDescriptorIsUnknown_thenThrowsValidationExceptionAndRollsBack() {
        final MarkRegistration registration = storageHelper.store(RegistrationGenerator.generateAsMark());
        final MarkDescriptor existingDescriptor = storageHelper.store(MarkDescriptorGenerator.generate());
        storageHelper.store(MarkDescriptorToMarkRegistration.createNew(existingDescriptor, registration));

        assertThatThrownBy(() -> handlerUnderTest.update(new UpdateMarkAttributesUseCase.Input(
                registration.getId(), "DEF", "456", List.of(), List.of(UUID.randomUUID()))))
                .isInstanceOf(PreziusValidationException.class);

        final MarkRegistration persisted = markRegistrationJpaRepository.findById(registration.getId()).orElseThrow();
        assertThat(persisted.getCharactersCombination()).isEqualTo(registration.getCharactersCombination());
        assertThat(persisted.getNumbersCombination()).isEqualTo(registration.getNumbersCombination());
        assertThat(storedDescriptorIds()).containsExactly(existingDescriptor.getId());
    }

    @Test
    void whenRegistrationIsUnknown_thenThrowsRegistrationNotFoundException() {
        final UpdateMarkAttributesUseCase.Input input = new UpdateMarkAttributesUseCase.Input(
                UUID.randomUUID(), "DEF", "456", List.of(), List.of());

        assertThatThrownBy(() -> handlerUnderTest.update(input))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    private List<UUID> storedFrameIds() {
        return markFrameToMarkRegistrationJpaRepository.findAll().stream()
                .map(link -> link.getId().getMarkFrameId())
                .toList();
    }

    private List<UUID> storedDescriptorIds() {
        return markDescriptorToMarkRegistrationJpaRepository.findAll().stream()
                .map(link -> link.getId().getMarkDescriptorId())
                .toList();
    }
}
