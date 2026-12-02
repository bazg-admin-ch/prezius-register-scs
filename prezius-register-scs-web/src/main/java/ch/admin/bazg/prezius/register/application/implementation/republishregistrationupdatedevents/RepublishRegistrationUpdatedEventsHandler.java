package ch.admin.bazg.prezius.register.application.implementation.republishregistrationupdatedevents;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.RepublishRegistrationUpdatedEventsUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
class RepublishRegistrationUpdatedEventsHandler implements RepublishRegistrationUpdatedEventsUseCase {

    private final GetRegistrationPort getRegistrationPort;
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;

    @Override
    @Transactional
    public void process(final List<UUID> registrationIdFilter) {
        (registrationIdFilter != null ? getRegistrationPort.getAllById(registrationIdFilter) : getRegistrationPort.getAll())
                .forEach(registration -> {
                    if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
                        log.info("regenerating pdf document ids for registration {}", registration.getId());
                        registration.regeneratePdfDocumentId();
                    }
                    sendRegistrationUpdatedEventPort.sendRegistrationUpdatedEvent(registration);
                });
    }
}
