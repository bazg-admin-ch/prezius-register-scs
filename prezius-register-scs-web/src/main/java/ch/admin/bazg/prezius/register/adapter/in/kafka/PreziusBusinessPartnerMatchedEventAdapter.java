package ch.admin.bazg.prezius.register.adapter.in.kafka;

import ch.admin.bazg.prezius.event.bpmatching.LegacyOwnerReference;
import ch.admin.bazg.prezius.event.bpmatching.PreziusBusinessPartnerMatchedEvent;
import ch.admin.bazg.prezius.register.application.ports.in.usecase.AssignBusinessPartnerToRegistrationUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class PreziusBusinessPartnerMatchedEventAdapter {

    private final AssignBusinessPartnerToRegistrationUseCase assignBusinessPartnerToRegistrationUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusBusinessPartnerMatchedEvent event) {
        assignBusinessPartnerToRegistrationUseCase.assign(
                event.getReferences().getBusinessPartnerReference().getBusinessPartnerId(),
                event.getReferences().getLegacyOwnerReferences()
                     .stream()
                     .map(LegacyOwnerReference::getLegacyOwnerId)
                     .map(UUID::fromString)
                     .toList());
    }
}
