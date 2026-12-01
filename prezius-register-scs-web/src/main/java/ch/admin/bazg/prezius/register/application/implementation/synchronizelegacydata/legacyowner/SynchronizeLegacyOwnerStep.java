package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.legacyowner;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetInhaberPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreLegacyOwnerPort;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeLegacyOwnerStep extends AbstractSynchronizationStep<Long, Inhaber, LegacyOwner> {

    private final GetInhaberPort getInhaberPort;
    private final GetLegacyOwnerPort getLegacyOwnerPort;
    private final StoreLegacyOwnerPort storeLegacyOwnerPort;

    @Override
    public List<Inhaber> fetchLegacyEntities(final List<Long> inhaberSequenceNumbers) {
        return getInhaberPort.findAllById(inhaberSequenceNumbers);
    }

    @Override
    public Map<Long, LegacyOwner> fetchPreziusEntitiesMap(final List<Long> inhaberIds) {
        return getLegacyOwnerPort.getAllByLegacySequenceNumbers(inhaberIds)
                                 .stream()
                                 .collect(Collectors.toMap(LegacyOwner::getLegacySequenceNumber, legacyOwner -> legacyOwner));
    }

    @Override
    public void createNewPreziusEntity(final Inhaber inhaber) {
        final var newLegacyOwner = LegacyOwner.createFromLegacyData(
                inhaber.getId(), inhaber.getName(),
                inhaber.getAdress1(), inhaber.getAdress2(),
                inhaber.getAdress3(), inhaber.getPlzPlz(),
                inhaber.getPlzOrt(), inhaber.getLand(),
                inhaber.getTelefon1(), inhaber.getTelefon2(),
                inhaber.getIntTel(), inhaber.getEMail(),
                inhaber.getSpc(), inhaber.getKonPerson(),
                inhaber.getGeschart(), inhaber.getBemerkung(),
                inhaber.getDc(), inhaber.getDm());
        storeLegacyOwnerPort.store(newLegacyOwner);
    }

    @Override
    public void updatePreziusEntity(final Inhaber inhaber, final LegacyOwner legacyOwner) {
        legacyOwner.synchronizeWithLegacyData(
                inhaber.getName(), inhaber.getAdress1(),
                inhaber.getAdress2(), inhaber.getAdress3(),
                inhaber.getPlzPlz(), inhaber.getPlzOrt(), inhaber.getLand(),
                inhaber.getTelefon1(), inhaber.getTelefon2(),
                inhaber.getIntTel(), inhaber.getEMail(),
                inhaber.getSpc(), inhaber.getKonPerson(),
                inhaber.getGeschart(), inhaber.getBemerkung(),
                inhaber.getDm());
        storeLegacyOwnerPort.store(legacyOwner);
    }
}
