package ch.admin.bazg.prezius.register.application.ports.out.persistence;

import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetRegistrationPort {

    Optional<Registration> getById(UUID id);

    List<Registration> getAll();

    List<Registration> getAllById(Collection<UUID> ids);

    List<Registration> findAllRegisteredBetweenYears(int fromYearInclusive, int toYearExclusive);
}
