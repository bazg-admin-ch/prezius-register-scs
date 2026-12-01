package ch.admin.bazg.prezius.register.application.implementation;

import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SendInitialRegistrationCreatedEventsHandlerIT extends ITBase {

    private final SendInitialRegistrationCreatedEventsHandler handlerUnderTest;
    @MockitoBean
    private final TransactionalOutbox transactionalOutbox;
    private final ArgumentCaptor<PreziusRegistrationCreatedEvent> eventCaptor = ArgumentCaptor.forClass(PreziusRegistrationCreatedEvent.class);

    @Test
    void whenInitialCreationEventSendingTriggered_thenEventsForAllMarksAndLicencesAreSent() {
        final LicenceRegistration licenceRegistration = storageHelper.store(RegistrationGenerator.generateAsLicence(r -> r.registeredOn(LocalDate.of(2022, 1, 1))));
        final MarkRegistration markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.registeredOn(LocalDate.of(2022, 1, 1))));

        handlerUnderTest.sendEvents(2020, 2024);

        verify(transactionalOutbox, times(2)).sendMessage(
                eventCaptor.capture(),
                eq(PreziusRegistrationCreatedEvent.TypeRef.DEFAULT_TOPIC));

        assertWith(eventCaptor.getAllValues(), events -> {
            assertThat(events).hasSize(2);
            assertWith(events.getFirst(), event -> {
                assertThat(event.getReferences().getRegistrationReference().getType()).isEqualTo(licenceRegistration.getType().name());
                assertThat(event.getReferences().getRegistrationReference().getSubtype()).isEqualTo(RegistrationSubtype.MELTERS_LICENCE);
            });
            assertWith(events.getLast(), event -> {
                assertThat(event.getReferences().getRegistrationReference().getType()).isEqualTo(markRegistration.getType().name());
                assertThat(event.getReferences().getRegistrationReference().getSubtype()).isEqualTo(RegistrationSubtype.RESPONSIBILITY_MARK);
            });
        });

    }

}
