package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberJnPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungTypMapper;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeRegistrationChangeLogInhaberJnStep extends AbstractSynchronizationStep<InhaberJnCompositeKey, InhaberJn, RegistrationChangeLog> {

    private final GetInhaberJnPort getInhaberJnPort;
    private final GetLegacyOwnerPort getLegacyOwnerPort;
    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final GetRegistrationChangeLogPort getRegistrationChangeLogPort;
    private final StoreRegistrationChangeLogPort storeRegistrationChangeLogPort;
    private final BewilligungTypMapper bewilligungTypMapper;

    @Override
    public List<InhaberJn> fetchLegacyEntities(final List<InhaberJnCompositeKey> inhaberJnSequenceNumbers) {
        return getInhaberJnPort.findAllById(inhaberJnSequenceNumbers);
    }

    @Override
    public Map<InhaberJnCompositeKey, RegistrationChangeLog> fetchPreziusEntitiesMap(final List<InhaberJnCompositeKey> inhaberJnCompositeKeys) {
        final var inhaberJnCompositeKeyMap = inhaberJnCompositeKeys.stream()
                .collect(Collectors.toMap(InhaberJnCompositeKey::asString, key -> key));
        return getRegistrationChangeLogPort.getAllByLegacyInhaberJnCompositeKeys(new ArrayList<>(inhaberJnCompositeKeyMap.keySet()))
                                 .stream()
                                 .collect(Collectors.toMap(
                                         registrationChangeLog -> inhaberJnCompositeKeyMap.get(registrationChangeLog.getLegacyInhaberJnCompositeKey()),
                                         registrationChangeLog -> registrationChangeLog,
                                         (rcl1, rcl2) -> rcl1)); // we can have the same composite key several times for different registrations
                                                                 // we only need to return one here, because we never update the entity
    }

    @Override
    public void createNewPreziusEntity(final InhaberJn inhaberJn) {
        final var legacyOwnerOptional = findLegacyOwnerBySeqNumber(inhaberJn);

        // some legacy owners may have been deleted, in this case we ignore the InhaberJn
        if(legacyOwnerOptional.isEmpty()) {
            return;
        }

        final var licenceTypeWhiteList = Bewilligung.BEWILLIGUNG_TYP_WHITE_LIST.stream().map(bewilligungTypMapper::toLicenceType).toList();
        final var legacyOwner = legacyOwnerOptional.get();
        getLicenceRegistrationPort.getByLegacyOwnerIdAndLicenceType(legacyOwner.getId(), licenceTypeWhiteList).forEach(registration ->
            storeNewRegistrationChangeLog(inhaberJn, registration, legacyOwner)
        );
        getMarkRegistrationPort.getByLegacyOwnerId(legacyOwner.getId()).forEach(registration ->
            storeNewRegistrationChangeLog(inhaberJn, registration, legacyOwner)
        );
    }

    @Override
    public void updatePreziusEntity(final InhaberJn inhaberJn, final RegistrationChangeLog registrationChangeLog) {
        // registration change logs are never updated
    }

    private Optional<LegacyOwner> findLegacyOwnerBySeqNumber(final InhaberJn inhaberJn) {
        return getLegacyOwnerPort.getByLegacySequenceNumber(inhaberJn.getSeqNr());
    }

    private void storeNewRegistrationChangeLog(final InhaberJn inhaberJn, final Registration registration, LegacyOwner legacyOwner) {
        final var newRegistrationChangeLog = RegistrationChangeLog.createFromInhaberJnLegacyData(
                inhaberJn.getId().asString(),
                RegistrationChangeType.BUSINESS_PARTNER_CHANGE, registration,
                inhaberJn.getDm(), legacyOwner.getId());
        storeRegistrationChangeLogPort.store(newRegistrationChangeLog);
    }
}
