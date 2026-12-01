package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markregistration;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyLicenceRegistrationSequenceNumberPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationCommentPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungTypMapper;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenTypMapper;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeMarkRegistrationStep extends AbstractSynchronizationStep<ZeichenCompositeKey, Zeichen, MarkRegistration> {

    private final GetZeichenPort getZeichenPort;
    private final GetMarkRegistrationPort getMarkRegistrationsPort;
    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final GetLegacyOwnerPort getLegacyOwnerPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final StoreRegistrationCommentPort storeRegistrationCommentPort;
    private final ZeichenTypMapper zeichenTypMapper;
    private final BewilligungTypMapper bewilligungTypMapper;
    private final GetLegacyLicenceRegistrationSequenceNumberPort getLegacyLicenceRegistrationSequenceNumberPort;
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;

    @Override
    public List<Zeichen> fetchLegacyEntities(final List<ZeichenCompositeKey> zeichenIds) {
        return getZeichenPort.findAllById(zeichenIds);
    }

    @Override
    public Map<ZeichenCompositeKey, MarkRegistration> fetchPreziusEntitiesMap(final List<ZeichenCompositeKey> zeichenIds) {
        final List<Long> sequenceNumbers = zeichenIds.stream().map(ZeichenCompositeKey::seqNr).toList();
        return getMarkRegistrationsPort.getByShabSequenceNumbers(sequenceNumbers)
                                       .stream()
                                       .collect(Collectors.toMap(this::mapToZeichenId, markRegistration -> markRegistration));
    }

    public ZeichenCompositeKey mapToZeichenId(final MarkRegistration markRegistration) {
        final var zeichenTyp = zeichenTypMapper.toZeichenTyp(markRegistration.getMarkType());
        return new ZeichenCompositeKey(markRegistration.getShabSequenceNumber(), zeichenTyp);
    }

    @Override
    public void createNewPreziusEntity(final Zeichen zeichen) {
        final var markType = zeichenTypMapper.toMarkType(zeichen.getTyp(), zeichen.isKm());
        final var legacyOwner = findLegacyOwnerBySeqNumber(zeichen);
        final boolean elevated = mapErhabenToElevated(zeichen);

        final var newMarkRegistration = MarkRegistration.createFromLegacyData(
                markType, zeichen.getSeqNr(),
                legacyOwner, legacyOwner.getMatchedBusinessPartner(),
                zeichen.getBemerkung(),
                zeichen.getEingang(), zeichen.getEintrag(),
                zeichen.getGueltAb(), zeichen.getErneuDat(),
                zeichen.getVerfall(), zeichen.getGeloescht(),
                zeichen.getBuKombi(), zeichen.getZaKombi(),
                elevated, zeichen.getDc(), zeichen.getDm()
                                                                             );

        final var matchingLicenceRegistration = findExistingLicenceRegistrationOfMaybeCreateNew(zeichen, newMarkRegistration);
        newMarkRegistration.assignLicenceRegistration(matchingLicenceRegistration);

        storeRegistrationPort.store(newMarkRegistration);
        storeRemarkAsComment(newMarkRegistration);
        sendRegistrationCreatedEventPort.sendRegistrationCreatedEvent(newMarkRegistration, null, false);
    }

    @Override
    public void updatePreziusEntity(final Zeichen zeichen, final MarkRegistration markRegistration) {
        final var legacyOwner = findLegacyOwnerBySeqNumber(zeichen);
        final boolean elevated = mapErhabenToElevated(zeichen);
        final String oldRemark = markRegistration.getRemark();
        markRegistration.synchronizeWithLegacyData(
                legacyOwner, legacyOwner.getMatchedBusinessPartner(),
                zeichen.getBemerkung(),
                zeichen.getEingang(), zeichen.getEintrag(),
                zeichen.getGueltAb(), zeichen.getErneuDat(),
                zeichen.getVerfall(), zeichen.getGeloescht(),
                zeichen.getBuKombi(), zeichen.getZaKombi(),
                elevated, zeichen.getDm());

        storeRegistrationPort.store(markRegistration);
        if (StringUtils.hasText(zeichen.getBemerkung()) && !zeichen.getBemerkung().equals(oldRemark)) {
            storeRemarkAsComment(markRegistration);
        }
        sendRegistrationUpdatedEventPort.sendRegistrationUpdatedEvent(markRegistration);
    }

    private LegacyOwner findLegacyOwnerBySeqNumber(final Zeichen zeichen) {
        return getLegacyOwnerPort.getByLegacySequenceNumber(zeichen.getInhSeqNr())
                                 .orElseThrow(() -> new SynchronizationInconsistencyException("LegacyOwner", Map.of("seqNr", zeichen.getInhSeqNr()), "MarkRegistration"));
    }

    private boolean mapErhabenToElevated(final Zeichen zeichen) {
        return Optional.ofNullable(zeichen.getErhaben())
                       .map(Zeichen.ErhabenState::isElevated)
                       .orElse(false);
    }

    private LicenceRegistration findExistingLicenceRegistrationOfMaybeCreateNew(final Zeichen zeichen, final MarkRegistration newMarkRegistration) {
        if (zeichen.getBewSeqNr() != null && zeichen.getBewTyp() != null) {
            return findLicenceRegistrationIfPresent(zeichen);
        } else if (newMarkRegistration.getMarkType() == MarkType.INDIVIDUAL_MELTERS_MARK) {
            //create new
            return createNewIndividualMeltersLicenceRegistration(newMarkRegistration);
        } else {
            return null;
        }
    }

    private LicenceRegistration findLicenceRegistrationIfPresent(final Zeichen zeichen) {
        return Optional.ofNullable(bewilligungTypMapper.toLicenceType(zeichen.getBewTyp()))
                       .flatMap(licenceType -> getLicenceRegistrationPort.getByShabSequenceNumberAndLicenceType(zeichen.getBewSeqNr(), licenceType))
                       .orElse(null);
    }

    private LicenceRegistration createNewIndividualMeltersLicenceRegistration(final MarkRegistration markRegistration) {
        final var sequenceNumber = getLegacyLicenceRegistrationSequenceNumberPort.incrementAndGetSequenceNumber();
        final LicenceRegistration newIndividualMeltersLicenceRegistration = LicenceRegistration.createNewFromIndividualMeltersMark(markRegistration, sequenceNumber);
        final var storedRegistration = (LicenceRegistration) storeRegistrationPort.store(newIndividualMeltersLicenceRegistration);
        storeRemarkAsComment(storedRegistration);
        return storedRegistration;
    }

    private void storeRemarkAsComment(final Registration registration) {
        if (StringUtils.hasText(registration.getRemark())) {
            storeRegistrationCommentPort.store(RegistrationComment.createNew(
                    registration, registration.getRemark(), UserAuditMetadata.ofSystem()));
        }
    }
}
