package ch.admin.bazg.prezius.register.application.ports.in;

public interface SendInitialRegistrationCreatedEventsUseCase {
    void sendEvents(int fromYearInclusive, int toYearExclusive);
}
