package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframeconnection;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuRahmenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkFramesPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkFrameToMarkRegistrationPort;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenTypMapper;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeMarkFrameConnectionStep extends AbstractSynchronizationStep<ZuRahmenCompositeKey, ZuRahmen, MarkFrameToMarkRegistration> {

    private final GetZuRahmenPort getZuRahmenPort;
    private final GetZeichenPort getZeichenPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final GetMarkFramesPort getMarkFramesPort;
    private final StoreMarkFrameToMarkRegistrationPort storeMarkFrameToMarkRegistrationPort;
    private final ZeichenTypMapper zeichenTypMapper;

    @Override
    public List<ZuRahmen> fetchLegacyEntities(final List<ZuRahmenCompositeKey> zuRahmenIds) {
        return getZuRahmenPort.findAllById(zuRahmenIds);
    }

    @Override
    public Map<ZuRahmenCompositeKey, MarkFrameToMarkRegistration> fetchPreziusEntitiesMap(final List<ZuRahmenCompositeKey> zuRahmenIds) {
        final List<Long> zeichenSequenceNumbers = zuRahmenIds
                .stream()
                .map(ZuRahmenCompositeKey::zeiSeqNr)
                .toList();
        return getMarkRegistrationPort.getByShabSequenceNumbersWithEagerlyFetchedObjects(zeichenSequenceNumbers)
                                      .stream()
                                      .flatMap(markRegistration -> markRegistration.getMarkFrameToMarkRegistrationSet().stream())
                                      .collect(Collectors.toMap(this::mapToZuRahmenId, connection -> connection));
    }

    @Override
    public void createNewPreziusEntity(final ZuRahmen zuRahmen) {
        final var markRegistration = this.findMarkRegistration(zuRahmen);
        final var markFrame = this.findMarkFrame(zuRahmen);
        final var newConnection = MarkFrameToMarkRegistration.createFromLegacyData(
                markFrame, markRegistration, zuRahmen.getDc());
        storeMarkFrameToMarkRegistrationPort.store(newConnection);
    }

    @Override
    public void updatePreziusEntity(final ZuRahmen zuRahmen, final MarkFrameToMarkRegistration markFrameToMarkRegistration) {
        markFrameToMarkRegistration.synchronizeWithLegacyData(zuRahmen.getDm());
        storeMarkFrameToMarkRegistrationPort.store(markFrameToMarkRegistration);
    }

    private MarkRegistration findMarkRegistration(final ZuRahmen zuRahmen) {
        final var foundZeichen = this.findZeichen(zuRahmen);
        final var markType = zeichenTypMapper.toMarkType(foundZeichen.getTyp(), foundZeichen.isKm());
        return getMarkRegistrationPort.getByShabSequenceNumberAndType(foundZeichen.getSeqNr(), markType)
                .orElseThrow(() -> new SynchronizationInconsistencyException(
                        MarkRegistration.class.getSimpleName(),
                        Map.of("seqNr", foundZeichen.getSeqNr(), "type", markType),
                        MarkFrameToMarkRegistration.class.getSimpleName()));
    }

    private MarkFrame findMarkFrame(final ZuRahmen zuRahmen) {
        return getMarkFramesPort.getByLegacySequenceNumber(zuRahmen.getRamSeqNr())
                .orElseThrow(() -> new SynchronizationInconsistencyException(
                        MarkFrame.class.getSimpleName(),
                        Map.of("seqNr", zuRahmen.getRamSeqNr()),
                        MarkFrameToMarkRegistration.class.getSimpleName()));
    }

    private Zeichen findZeichen(final ZuRahmen zuRahmen) {
        final var zeichenId = new ZeichenCompositeKey(zuRahmen.getZeiSeqNr(), zuRahmen.getZeiTyp());
        return getZeichenPort.findById(zeichenId)
                             .orElseThrow(() -> new SynchronizationInconsistencyException(
                                     Zeichen.class.getSimpleName(),
                                     Map.of("seqNr", zeichenId.seqNr(), "typ", zeichenId.typ()),
                                     MarkFrameToMarkRegistration.class.getSimpleName()));
    }

    private ZuRahmenCompositeKey mapToZuRahmenId(final MarkFrameToMarkRegistration markFrameToMarkRegistration) {
        final var zeichenTyp = zeichenTypMapper.toZeichenTyp(markFrameToMarkRegistration.getMarkRegistration().getMarkType());
        return new ZuRahmenCompositeKey(
                markFrameToMarkRegistration.getMarkFrame().getLegacySequenceNumber(),
                markFrameToMarkRegistration.getMarkRegistration().getShabSequenceNumber(),
                zeichenTyp);
    }
}
