package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframe;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetRahmenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkFramePort;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeMarkFrameStep extends AbstractSynchronizationStep<Long, Rahmen, MarkFrame> {

    private final GetRahmenPort getRahmenPort;
    private final GetMarkFramesPort getMarkFramesPort;
    private final StoreMarkFramePort storeMarkFramePort;

    @Override
    public List<Rahmen> fetchLegacyEntities(final List<Long> rahmenSequenceNumbers) {
        return getRahmenPort.findAllById(rahmenSequenceNumbers);
    }

    @Override
    public Map<Long, MarkFrame> fetchPreziusEntitiesMap(final List<Long> rahmenIds) {
        return getMarkFramesPort.getByLegacySequenceNumbers(rahmenIds)
                                 .stream()
                                 .collect(Collectors.toMap(MarkFrame::getLegacySequenceNumber, markFrame -> markFrame));
    }

    @Override
    public void createNewPreziusEntity(final Rahmen rahmen) {
        final var newMarkFrame = MarkFrame.createFromLegacyData(
                rahmen.getId(), rahmen.getBeschreibD(),
                rahmen.getBeschreibF(), rahmen.getBeschreibI(),
                rahmen.getBeschreibE(), rahmen.getBemerkung(),
                rahmen.getDc(), rahmen.getDm()
                );
        storeMarkFramePort.store(newMarkFrame);
    }

    @Override
    public void updatePreziusEntity(final Rahmen rahmen, final MarkFrame markFrame) {
        markFrame.synchronizeWithLegacyData(
                rahmen.getBeschreibD(), rahmen.getBeschreibF(),
                rahmen.getBeschreibI(), rahmen.getBeschreibE(),
                rahmen.getBemerkung(), rahmen.getDm());
        storeMarkFramePort.store(markFrame);
    }
}
