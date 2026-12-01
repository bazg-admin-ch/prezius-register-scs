package ch.admin.bazg.prezius.register.application.implementation;

import ch.admin.bazg.prezius.register.application.ports.in.SendInitialRegistrationCreatedEventsUseCase;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class SendInitialRegistrationCreatedEventsHandler implements SendInitialRegistrationCreatedEventsUseCase {

    private final GetRegistrationPort getRegistrationPort;
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;

    @Override
    public void sendEvents(final int fromYearInclusive, final int toYearExclusive) {
        getRegistrationPort.findAllRegisteredBetweenYears(fromYearInclusive, toYearExclusive)
              .forEach(registration -> sendRegistrationCreatedEventPort.sendRegistrationCreatedEvent(registration, null, false));
    }

}
