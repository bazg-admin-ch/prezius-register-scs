package ch.admin.bazg.prezius.register.adapter.in.rest.ui.markregistration;

import ch.admin.bazg.prezius.common.exceptions.PreziusValidationException;
import ch.admin.bazg.prezius.register.api.ui.api.MarkAttributesApi;
import ch.admin.bazg.prezius.register.api.ui.model.TranslatedItemDto;
import ch.admin.bazg.prezius.register.api.ui.model.UpdateMarkRegistrationAttributesRequestDto;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.UpdateMarkAttributesUseCase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
class MarkAttributesUiRestController implements MarkAttributesApi {

    /* Port can only be used here, because we directly get the MarkFrames from the DB without any other logic. As soon as we need any additional logic here, we have to create a In-Port (Query) */
    private final GetMarkFramesPort getMarkFramesPort;
    private final GetMarkDescriptorPort getMarkDescriptorPort;

    private final TranslatedItemResponseMapper translatedItemResponseMapper;
    private final UpdateMarkAttributesUseCase updateMarkAttributesUseCase;

    @Override
    public ResponseEntity<List<TranslatedItemDto>> getMarkFrames() {
        return ResponseEntity.ok(translatedItemResponseMapper.toDtoListFromMarkFrames(getMarkFramesPort.getAll()));
    }

    @Override
    public ResponseEntity<List<TranslatedItemDto>> getMarkDescriptors() {
        return ResponseEntity.ok(translatedItemResponseMapper.toDtoListFromMarkDescriptors(getMarkDescriptorPort.getAll()));
    }

    @Override
    @PreAuthorize("hasRoleForAllPartners('marklicence-registration', 'update')")
    public ResponseEntity<Void> updateMarkRegistrationAttributes(final UUID registrationId,
                                                                  final UpdateMarkRegistrationAttributesRequestDto request) {
        if (!FeatureFlags.PREZIUS_3_0.isActive()) {
            log.info("Feature flag PREZIUS_3_0 is disabled, skipping attribute update of mark registration {}", registrationId);
            return ResponseEntity.notFound().build();
        }

        updateMarkAttributesUseCase.update(new UpdateMarkAttributesUseCase.Input(
                registrationId,
                request.getCharactersCombination(),
                request.getNumbersCombination(),
                copyIds(request.getMarkFrameIds(), "markFrameIds"),
                copyIds(request.getMarkDescriptorIds(), "markDescriptorIds")
        ));
        return ResponseEntity.noContent().build();
    }

    private List<UUID> copyIds(final Set<UUID> ids, final String fieldName) {
        if (ids == null) {
            return null;
        }
        if (ids.stream().anyMatch(Objects::isNull)) {
            throw new PreziusValidationException(fieldName + " must not contain null values");
        }
        return List.copyOf(ids);
    }
}
