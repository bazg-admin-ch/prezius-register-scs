package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptor;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetMerkmalPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorPort;
import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeMarkDescriptorStep extends AbstractSynchronizationStep<Long, Merkmal, MarkDescriptor> {

    private final GetMerkmalPort getMerkmalPort;
    private final GetMarkDescriptorPort getMarkDescriptorPort;
    private final StoreMarkDescriptorPort storeMarkDescriptorPort;

    @Override
    public List<Merkmal> fetchLegacyEntities(final List<Long> merkmalSequenceNumbers) {
        return getMerkmalPort.findAllById(merkmalSequenceNumbers);
    }

    @Override
    public Map<Long, MarkDescriptor> fetchPreziusEntitiesMap(final List<Long> merkmalSequenceNumbers) {
        return getMarkDescriptorPort.getByLegacySequenceNumbers(merkmalSequenceNumbers)
                                    .stream()
                                    .collect(Collectors.toMap(MarkDescriptor::getLegacySequenceNumber, markFrame -> markFrame));
    }

    @Override
    public void createNewPreziusEntity(final Merkmal merkmal) {
        final var newDescriptor = MarkDescriptor.createFromLegacyData(
                merkmal.getSeqNr(),
                merkmal.getBezeichD(), merkmal.getBezeichF(),
                merkmal.getBezeichI(), merkmal.getBezeichE(),
                merkmal.getBemerkung(),
                merkmal.getDc(), merkmal.getDm());
        storeMarkDescriptorPort.store(newDescriptor);
    }

    @Override
    public void updatePreziusEntity(final Merkmal merkmal, final MarkDescriptor markDescriptor) {
        markDescriptor.synchronizeWithLegacyData(
                merkmal.getBezeichD(), merkmal.getBezeichF(),
                merkmal.getBezeichI(), merkmal.getBezeichE(),
                merkmal.getBemerkung(), merkmal.getDm());
        storeMarkDescriptorPort.store(markDescriptor);
    }

}
