package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptorconnection;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZuMerkmalPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkDescriptorPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreMarkDescriptorToMarkRegistrationPort;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenTypMapper;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeMarkDescriptorConnectionStep extends AbstractSynchronizationStep<ZuMerkmalCompositeKey, ZuMerkmal, MarkDescriptorToMarkRegistration> {

    private final GetZuMerkmalPort getZuMerkmalPort;
    private final GetZeichenPort getZeichenPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final GetMarkDescriptorPort getMarkDescriptorPort;
    private final StoreMarkDescriptorToMarkRegistrationPort storeMarkDescriptorToMarkRegistrationPort;
    private final ZeichenTypMapper zeichenTypMapper;

    @Override
    public List<ZuMerkmal> fetchLegacyEntities(final List<ZuMerkmalCompositeKey> zuMerkmalIds) {
        return getZuMerkmalPort.findAllById(zuMerkmalIds);
    }

    @Override
    public Map<ZuMerkmalCompositeKey, MarkDescriptorToMarkRegistration> fetchPreziusEntitiesMap(final List<ZuMerkmalCompositeKey> zuMerkmalIds) {
        final List<Long> zeichenSequenceNumbers = zuMerkmalIds
                .stream()
                .map(ZuMerkmalCompositeKey::zeiSeqNr)
                .toList();
        return getMarkRegistrationPort.getByShabSequenceNumbersWithEagerlyFetchedObjects(zeichenSequenceNumbers)
                                      .stream()
                                      .flatMap(markRegistration -> markRegistration.getMarkDescriptorToMarkRegistrationSet().stream())
                                      .collect(Collectors.toMap(this::mapToZuMerkmalId, connection -> connection));
    }

    @Override
    public void createNewPreziusEntity(final ZuMerkmal zuMerkmal) {
        final var markRegistration = this.findMarkRegistration(zuMerkmal);
        final var markDescriptor = this.findMarkDescriptor(zuMerkmal);
        final var newConnection = MarkDescriptorToMarkRegistration.createFromLegacyData(
                markDescriptor, markRegistration, zuMerkmal.getDc());
        storeMarkDescriptorToMarkRegistrationPort.store(newConnection);
    }

    @Override
    public void updatePreziusEntity(final ZuMerkmal zuMerkmal, final MarkDescriptorToMarkRegistration markDescriptorToMarkRegistration) {
        markDescriptorToMarkRegistration.synchronizeWithLegacyData(zuMerkmal.getDc());
        storeMarkDescriptorToMarkRegistrationPort.store(markDescriptorToMarkRegistration);

    }

    private MarkRegistration findMarkRegistration(final ZuMerkmal zuMerkmal) {
        final var foundZeichen = this.findZeichen(zuMerkmal);
        final var markType = zeichenTypMapper.toMarkType(foundZeichen.getTyp(), foundZeichen.isKm());
        return getMarkRegistrationPort.getByShabSequenceNumberAndType(foundZeichen.getSeqNr(), markType)
                .orElseThrow(() -> new SynchronizationInconsistencyException(
                        MarkRegistration.class.getSimpleName(),
                        Map.of("seqNr", foundZeichen.getSeqNr(), "type", markType),
                        MarkDescriptorToMarkRegistration.class.getSimpleName()));
    }

    private MarkDescriptor findMarkDescriptor(final ZuMerkmal zuMerkmal) {
        return getMarkDescriptorPort.getByLegacySequenceNumber(zuMerkmal.getMrkSeqNr())
                .orElseThrow(() -> new SynchronizationInconsistencyException(
                        MarkDescriptor.class.getSimpleName(),
                        Map.of("seqNr", zuMerkmal.getMrkSeqNr()),
                        MarkDescriptorToMarkRegistration.class.getSimpleName()));
    }

    private Zeichen findZeichen(final ZuMerkmal zuMerkmal) {
        final var zeichenId = new ZeichenCompositeKey(zuMerkmal.getZeiSeqNr(), zuMerkmal.getZeiTyp());
        return getZeichenPort.findById(zeichenId)
                             .orElseThrow(() -> new SynchronizationInconsistencyException(
                                     Zeichen.class.getSimpleName(),
                                     Map.of("seqNr", zeichenId.seqNr(), "typ", zeichenId.typ()),
                                     MarkDescriptorToMarkRegistration.class.getSimpleName()));
    }

    private ZuMerkmalCompositeKey mapToZuMerkmalId(final MarkDescriptorToMarkRegistration markDescriptorToMarkRegistration) {
        final var zeichenTyp = zeichenTypMapper.toZeichenTyp(markDescriptorToMarkRegistration.getMarkRegistration().getMarkType());
        return new ZuMerkmalCompositeKey(
                markDescriptorToMarkRegistration.getMarkDescriptor().getLegacySequenceNumber(),
                markDescriptorToMarkRegistration.getMarkRegistration().getShabSequenceNumber(),
                zeichenTyp);
    }
}
