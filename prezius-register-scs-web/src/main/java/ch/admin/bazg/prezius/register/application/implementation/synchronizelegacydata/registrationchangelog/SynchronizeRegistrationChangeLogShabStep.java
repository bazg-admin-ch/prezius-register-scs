package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.AbstractSynchronizationStep;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationRegistrationChangeLogInconsistencyException;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetBewilligungPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetShabPort;
import ch.admin.bazg.prezius.register.application.ports.out.legacyoracle.GetZeichenPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLegacyOwnerPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetLicenceRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetMarkRegistrationPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.GetRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.application.ports.out.persistence.StoreRegistrationChangeLogPort;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungTypMapper;
import ch.admin.bazg.prezius.register.domain.legacy.Registrierung;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import ch.admin.bazg.prezius.register.domain.legacy.ShabPublArtMapper;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenTypMapper;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.registration.Registration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j @Component
@RequiredArgsConstructor
class SynchronizeRegistrationChangeLogShabStep extends AbstractSynchronizationStep<Long, Shab, RegistrationChangeLog> {

    private final GetLegacyOwnerPort getLegacyOwnerPort;
    private final GetLicenceRegistrationPort getLicenceRegistrationPort;
    private final GetMarkRegistrationPort getMarkRegistrationPort;
    private final GetRegistrationChangeLogPort getRegistrationChangeLogPort;
    private final GetShabPort getShabPort;
    private final GetZeichenPort getZeichenPort;
    private final GetBewilligungPort getBewilligungPort;
    private final StoreRegistrationChangeLogPort storeRegistrationChangeLogPort;
    private final BewilligungTypMapper bewilligungTypMapper;
    private final ShabPublArtMapper shabPublArtMapper;
    private final ZeichenTypMapper zeichenTypMapper;

    @Override
    public List<Shab> fetchLegacyEntities(final List<Long> shabSequenceNumbers) {
        return getShabPort.findAllById(shabSequenceNumbers);
    }

    @Override
    public Map<Long, RegistrationChangeLog> fetchPreziusEntitiesMap(final List<Long> shabIds) {
        return getRegistrationChangeLogPort.getAllByLegacyShabSequenceNumbers(shabIds)
                                           .stream()
                                           .collect(Collectors.toMap(RegistrationChangeLog::getLegacyShabSequenceNumber,
                                                                     registrationChangeLog -> registrationChangeLog));
    }

    @Override
    public void createNewPreziusEntity(final Shab shab) {
        final var registration = findRegistrationBySeqNumber(shab);
        if (registration.isEmpty() || shab.getZukKmNr() != null) {
            return;
        }

        final var registrationChangeType = shabPublArtMapper.toRegistrationChangeType(shab.getPublArt());

        if (registrationChangeType == RegistrationChangeType.DELETION
                && getRegistrationChangeLogPort.existsByRegistrationIdAndChangeType(registration.get().getId(), RegistrationChangeType.DELETION)) {
            return;
        }

        final var legacyOwner = findLegacyOwnerBySeqNumber(shab);
        final LocalDate changedOn = resolveChangedOn(shab, registrationChangeType);
        final var newRegistrationChangeLog = RegistrationChangeLog.createFromShabLegacyData(
                shab.getSeqNr(), registrationChangeType, registration.get(),
                changedOn, legacyOwner.getId());
        storeRegistrationChangeLogPort.store(newRegistrationChangeLog);
        this.logDeletion(shab, registrationChangeType);
    }

    @Override
    public void updatePreziusEntity(final Shab shab, final RegistrationChangeLog registrationChangeLog) {
        final var registrationChangeType = shabPublArtMapper.toRegistrationChangeType(shab.getPublArt());
        final LocalDate changedOn = resolveChangedOn(shab, registrationChangeType);
        final var updatedRegistrationChangeLog = registrationChangeLog.toBuilder()
                                                                     .changeType(registrationChangeType)
                                                                     .changedOn(changedOn)
                                                                     .build();
        storeRegistrationChangeLogPort.store(updatedRegistrationChangeLog);
    }

    @Override
    // Remove this method after synchronizing on PROD
    protected void updatePreziusEntityIfLegacyEntityIsNewer(final Shab shab, final RegistrationChangeLog registrationChangeLog) {
        updatePreziusEntity(shab, registrationChangeLog);
    }

    private LocalDate resolveChangedOn(final Shab shab, final RegistrationChangeType changeType) {
        return switch (changeType) {
            case REGISTRATION -> findRegistrierung(shab).map(Registrierung::getEintrag).orElse(shab.getShabDat());
            case RENEWAL -> Optional.ofNullable(shab.getErneuDat()).orElseGet(shab::getShabDat);
            case DELETION -> {
                final var registrierung = findRegistrierung(shab);
                final var geloescht = registrierung.map(Registrierung::getGeloescht);
                yield geloescht.orElseGet(() -> registrierung.map(Registrierung::getVerfall).orElse(shab.getShabDat()));
            }
            case TRANSFER_OF_MARK -> Optional.ofNullable(shab.getGueltAb()).orElseGet(shab::getShabDat);
            default -> shab.getShabDat();
        };
    }

    private LegacyOwner findLegacyOwnerBySeqNumber(final Shab shab) {
        return getLegacyOwnerPort.getByLegacySequenceNumber(shab.getInhSeqNr())
                                 .orElseThrow(() -> new SynchronizationInconsistencyException(
                                         "LegacyOwner",
                                         Map.of("seqNr", shab.getInhSeqNr()),
                                         RegistrationChangeLog.class.getSimpleName()));
    }

    private Optional<Registration> findRegistrationBySeqNumber(final Shab shab) {
        if (hasZeichen(shab)) {
            return findMarkRegistration(shab);
        } else if (hasBewilligung(shab)) {
            if (Bewilligung.BEWILLIGUNG_TYP_WHITE_LIST.contains(shab.getBewTyp())) {
                return findLicenceRegistration(shab);
            } else {
                return Optional.empty();
            }
        } else {
            throw new SynchronizationRegistrationChangeLogInconsistencyException(shab.getSeqNr());
        }
    }

    private Optional<Registration> findMarkRegistration(final Shab shab) {
        return this.findZeichen(shab)
                   .map(foundZeichen -> zeichenTypMapper.toMarkType(foundZeichen.getTyp(), foundZeichen.isKm()))
                   .flatMap(markType -> getMarkRegistrationPort.getByShabSequenceNumberAndType(shab.getZeiSeqNr(), markType))
                   .map(Registration.class::cast);

    }

    private Optional<? extends Registrierung> findRegistrierung(final Shab shab) {
        return hasZeichen(shab) ? findZeichen(shab) : findBewilligung(shab);
    }

    private Optional<Zeichen> findZeichen(final Shab shab) {
        final var zeichenId = new ZeichenCompositeKey(shab.getZeiSeqNr(), shab.getZeiTyp());
        return getZeichenPort.findById(zeichenId);
    }

    private Optional<Bewilligung> findBewilligung(final Shab shab) {
        final var bewilligungId = new BewilligungCompositeKey(shab.getBewSeqNr(), shab.getBewTyp());
        return getBewilligungPort.findById(bewilligungId);
    }

    private Optional<Registration> findLicenceRegistration(final Shab shab) {
        final var licenceType = bewilligungTypMapper.toLicenceType(shab.getBewTyp());
        return getLicenceRegistrationPort.getByShabSequenceNumberAndLicenceType(
                                                 shab.getBewSeqNr(),
                                                 licenceType)
                                         .map(Registration.class::cast);
    }

    private boolean hasZeichen(final Shab shab) {
        return shab.getZeiSeqNr() != null && shab.getZeiTyp() != null;
    }

    private boolean hasBewilligung(final Shab shab) {
        return shab.getBewSeqNr() != null && shab.getBewTyp() != null;
    }

    private void logDeletion(final Shab shab, final RegistrationChangeType registrationChangeType) {
        if (registrationChangeType != RegistrationChangeType.DELETION) {
            return;
        }
        log.info("""
                         SynchronizeRegistrationChangeLogShabStep: Created deletion of EMK SHAB entity:"
                         seqNr = {}, publArt = {}, shabDat = {}, erneuDat = {}, gueltAb = {},
                         inhSeqNr = {}, zeiSeqNr = {}, zeiTyp = {}, bewSeqNr = {}, bewTyp = {},
                         zukKmNr = {}, dm = {}, registrationChangeType = {}
                         """,
                 shab.getSeqNr(), shab.getPublArt(), shab.getShabDat(), shab.getErneuDat(), shab.getGueltAb(),
                 shab.getInhSeqNr(), shab.getZeiSeqNr(), shab.getZeiTyp(), shab.getBewSeqNr(), shab.getBewTyp(),
                 shab.getZukKmNr(), shab.getDm(), registrationChangeType
                );
    }
}
