package ch.admin.bazg.prezius.register.application.implementation.updatemarkattributes;

import ch.admin.bazg.prezius.common.exceptions.PreziusValidationException;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.UpdateMarkAttributesUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional
class UpdateMarkAttributesHandler implements UpdateMarkAttributesUseCase {

    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final GetMarkFramesPort getMarkFramesPort;
    private final GetMarkDescriptorPort getMarkDescriptorPort;
    private final StoreRegistrationPort storeRegistrationPort;

    @Override
    public void update(final Input input) {
        final MarkRegistration markRegistration = getMarkRegistrationPort.getById(input.registrationId())
                .orElseThrow(() -> new RegistrationNotFoundException(input.registrationId()));

        final Set<MarkFrameToMarkRegistration> frameLinks = distinct(input.markFrameIds()).stream()
                .map(getMarkFramesPort::getReferenceById)
                .map(markFrame -> MarkFrameToMarkRegistration.createNew(markFrame, markRegistration))
                .collect(Collectors.toSet());
        final Set<MarkDescriptorToMarkRegistration> descriptorLinks = distinct(input.markDescriptorIds()).stream()
                .map(getMarkDescriptorPort::getReferenceById)
                .map(markDescriptor -> MarkDescriptorToMarkRegistration.createNew(markDescriptor, markRegistration))
                .collect(Collectors.toSet());

        markRegistration.updateAttributes(input.charactersCombination(), input.numbersCombination(), frameLinks, descriptorLinks);
        try {
            storeRegistrationPort.storeAndFlush(markRegistration);
        } catch (final DataIntegrityViolationException exception) {
            // Unknown mark frame/descriptor IDs are rejected by the foreign key constraints
            throw new PreziusValidationException("Unknown mark frame or mark descriptor ID", exception);
        }
    }

    private List<UUID> distinct(final List<UUID> ids) {
        return ids == null ? List.of() : ids.stream().distinct().toList();
    }
}
