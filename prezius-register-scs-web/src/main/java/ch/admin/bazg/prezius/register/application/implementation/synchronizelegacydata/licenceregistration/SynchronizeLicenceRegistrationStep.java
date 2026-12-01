package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.licenceregistration;

import ch.admin.bazg.prezius.common.audit.UserAuditMetadata;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationCreatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.SendRegistrationUpdatedEventPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetBewilligungPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationCommentPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationPort;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungTypMapper;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationComment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
class SynchronizeLicenceRegistrationStep extends AbstractSynchronizationStep<BewilligungCompositeKey, Bewilligung, LicenceRegistration> {

    private final GetBewilligungPort getBewilligungPort;
    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final GetLegacyOwnerPort getLegacyOwnerPort;
    private final StoreRegistrationPort storeRegistrationPort;
    private final StoreRegistrationCommentPort storeRegistrationCommentPort;
    private final BewilligungTypMapper bewilligungTypMapper;
    private final SendRegistrationUpdatedEventPort sendRegistrationUpdatedEventPort;
    private final SendRegistrationCreatedEventPort sendRegistrationCreatedEventPort;

    @Override
    public List<Bewilligung> fetchLegacyEntities(final List<BewilligungCompositeKey> bewilligungIds) {
        return getBewilligungPort.findAllById(bewilligungIds);
    }

    @Override
    public Map<BewilligungCompositeKey, LicenceRegistration> fetchPreziusEntitiesMap(final List<BewilligungCompositeKey> bewilligungIds) {
        final List<Long> sequenceNumbers = bewilligungIds.stream().map(BewilligungCompositeKey::seqNr).toList();
        return getLicenceRegistrationPort.getAllByShabSequenceNumbers(sequenceNumbers)
                                         .stream()
                                         .collect(Collectors.toMap(this::mapToBewilligungId, licenceRegistration -> licenceRegistration))
                ;
    }

    public BewilligungCompositeKey mapToBewilligungId(final LicenceRegistration licenceRegistration) {
        final var zeichenTyp = bewilligungTypMapper.toBewilligungTyp(licenceRegistration.getLicenceType());
        return new BewilligungCompositeKey(licenceRegistration.getShabSequenceNumber(), zeichenTyp);
    }

    @Override
    public void createNewPreziusEntity(final Bewilligung bewilligung) {
        final var licenceType = bewilligungTypMapper.toLicenceType(bewilligung.getTyp());
        final var legacyOwner = findLegacyOwnerBySeqNumber(bewilligung);

        final var newLicenceRegistration = LicenceRegistration.createFromLegacyData(
                licenceType, bewilligung.getSeqNr(),
                legacyOwner, legacyOwner.getMatchedBusinessPartner(),
                bewilligung.getBemerkung(),
                bewilligung.getEingang(), bewilligung.getEintrag(),
                bewilligung.getGueltAb(), bewilligung.getErneuDat(),
                bewilligung.getVerfall(), bewilligung.getGeloescht(),
                bewilligung.getDc(), bewilligung.getDm());

        storeRegistrationPort.store(newLicenceRegistration);
        storeRemarkAsComment(newLicenceRegistration);
        sendRegistrationCreatedEventPort.sendRegistrationCreatedEvent(newLicenceRegistration, null, false);
    }

    @Override
    public void updatePreziusEntity(final Bewilligung bewilligung, final LicenceRegistration licenceRegistration) {
        final var legacyOwner = findLegacyOwnerBySeqNumber(bewilligung);
        final String oldRemark = licenceRegistration.getRemark();
        licenceRegistration.synchronizeWithLegacyData(
                legacyOwner, legacyOwner.getMatchedBusinessPartner(),
                bewilligung.getBemerkung(),
                bewilligung.getEingang(), bewilligung.getEintrag(),
                bewilligung.getGueltAb(), bewilligung.getErneuDat(),
                bewilligung.getVerfall(), bewilligung.getGeloescht(),
                bewilligung.getDm());

        storeRegistrationPort.store(licenceRegistration);
        if (StringUtils.hasText(bewilligung.getBemerkung()) && !bewilligung.getBemerkung().equals(oldRemark)) {
            storeRemarkAsComment(licenceRegistration);
        }
        sendRegistrationUpdatedEventPort.sendRegistrationUpdatedEvent(licenceRegistration);
    }

    private void storeRemarkAsComment(final LicenceRegistration registration) {
        if (StringUtils.hasText(registration.getRemark())) {
            storeRegistrationCommentPort.store(RegistrationComment.createNew(
                    registration, registration.getRemark(), UserAuditMetadata.ofSystem()));
        }
    }

    public LegacyOwner findLegacyOwnerBySeqNumber(final Bewilligung bewilligung) {
        return getLegacyOwnerPort.getByLegacySequenceNumber(bewilligung.getInhSeqNr())
                                 .orElseThrow(() -> new SynchronizationInconsistencyException("LegacyOwner", Map.of("seqNr", bewilligung.getInhSeqNr()), "LicenceRegistration"));
    }
}
