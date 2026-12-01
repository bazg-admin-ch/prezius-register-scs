package ch.admin.bazg.prezius.register.application.implementation.processbusinesspartneruidexpiration;

import ch.admin.bazg.prezius.register.application.ports.in.usecase.DeleteRegistrationsUseCase;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.ProcessBusinessPartnerUidExpirationUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationsWithExpiredBusinessPartnerUidPort;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeTrigger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
class ProcessBusinessPartnerUidExpirationHandler implements ProcessBusinessPartnerUidExpirationUseCase {

    private final GetRegistrationsWithExpiredBusinessPartnerUidPort getRegistrationsWithExpiredBusinessPartnerUidPort;
    private final DeleteRegistrationsUseCase deleteRegistrationsUseCase;

    @Override
    @Transactional
    public void process() {
        final var today = LocalDate.now();

        final var affectedRegistrations = getRegistrationsWithExpiredBusinessPartnerUidPort
                .findActivePurchaseRegistrationsWithInvalidBusinessPartnerUid(today);
        log.info("Found {} active purchase registrations with an invalid business partner UID", affectedRegistrations.size());

        affectedRegistrations.forEach(registration -> {
            if (FeatureFlags.PREZIUS_3_0.isActive()) {
                deleteRegistrationsUseCase.delete(registration.getId(), RegistrationChangeTrigger.BP_UID_EXPIRATION);
                log.info("Deactivated registration {} due to an invalid business partner UID", registration.getBusinessId());
            } else {
                log.warn("Registration {} has an invalid business partner UID and would be deactivated, " +
                                "but feature flag {} is disabled",
                        registration.getBusinessId(), FeatureFlags.PREZIUS_3_0);
            }
        });
    }
}
