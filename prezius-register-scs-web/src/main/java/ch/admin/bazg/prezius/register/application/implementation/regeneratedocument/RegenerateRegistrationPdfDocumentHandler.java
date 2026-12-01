package ch.admin.bazg.prezius.register.application.implementation.regeneratedocument;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.RegenerateRegistrationPdfDocumentUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationDocumentOutdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.exception.RegistrationNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class RegenerateRegistrationPdfDocumentHandler implements RegenerateRegistrationPdfDocumentUseCase {

    private final GetRegistrationPort getRegistrationPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final SendRegistrationDocumentOutdatedEventPort sendRegistrationDocumentOutdatedEventPort;

    @Override
    @Transactional
    public void process(final UUID registrationId) {
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            return;
        }

        final var registration = getRegistrationPort.getById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(registrationId));

        if (!registration.isPdfDocumentOutdated()) {
            return;
        }

        registration.regeneratePdfDocumentId();
        storeRegistrationPort.store(registration);
        sendRegistrationDocumentOutdatedEventPort.sendRegistrationDocumentOutdatedEvent(registration);
    }
}
