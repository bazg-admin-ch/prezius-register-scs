package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationRegistrationChangeLogInconsistencyException;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeRegistrationChangeLogShabStepIT extends ITBase {

    @Autowired
    private SynchronizeRegistrationChangeLogShabStep stepUnderTest;

    @Test
    void fetchLegacyEntities_shouldReturnShabList() {
        // Given
        final var seqNr1 = 5L;
        final var seqNr2 = 10L;
        storageHelper.store(shabGenerator.generate(shab -> shab.seqNr(seqNr1)));
        storageHelper.store(shabGenerator.generate(shab -> shab.seqNr(seqNr2)));

        // When
        final List<Shab> result = stepUnderTest.fetchLegacyEntities(List.of(seqNr1, seqNr2));

        // Then
        assertThat(result)
                .hasSize(2)
                .map(Shab::getSeqNr)
                .contains(seqNr1, seqNr2);
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedRegistrationChangeLogs() {
        // Given
        final long sequenceNumber1 = 45L;
        final long sequenceNumber2 = 78L;
        final long sequenceNumberNoRegistrationChangeLog = 123L;
        final var registrationChangeLog1 = storageHelper.store(RegistrationChangeLogGenerator.generate(rgl -> rgl.legacyShabSequenceNumber(sequenceNumber1)));
        final var registrationChangeLog2 = storageHelper.store(RegistrationChangeLogGenerator.generate(rgl -> rgl.legacyShabSequenceNumber(sequenceNumber2)));

        // When
        final var result = stepUnderTest.fetchPreziusEntitiesMap(List.of(sequenceNumber1, sequenceNumber2, sequenceNumberNoRegistrationChangeLog));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(sequenceNumber1).getId()).isEqualTo(registrationChangeLog1.getId());
        assertThat(result.get(sequenceNumber2).getId()).isEqualTo(registrationChangeLog2.getId());
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewRegistrationChangeLogForMark() {
        testCreateNewPreziusEntity(200L, 1, null, null, null, true);
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewRegistrationChangeLogForLicence() {
        testCreateNewPreziusEntity(null, null, 220L, 3, null, true);
    }

    @Test
    void createNewPreziusEntity_whenNotWhiteListedLicence_shouldNotCreateAndStoreNewRegistrationChangeLogForLicence() {
        testCreateNewPreziusEntity(null, null, 220L, 1, null, false);
    }

    @Test
    void createNewPreziusEntity_whenZukKmNrNotNull_shouldNotCreateAndStoreNewRegistrationChangeLog() {
        testCreateNewPreziusEntity(null, null, 220L, 1, 1L, false);
    }

    @Test
    void createNewPreziusEntity_whenShabWithInvalidValues_shouldTHrowException() {
        assertThrows(SynchronizationRegistrationChangeLogInconsistencyException.class,
                     () -> testCreateNewPreziusEntity(null, null, null, null, null, false));
    }

    @Test
    void createNewPreziusEntity_whenZeichenDoesNotExist_thenIgnore() {
        // Given
        final long inhSeqNr = 100L;
        final long zeichenSeqNr = 200L;
        final int zeichenTyp = 1;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhSeqNr)));
        storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichenSeqNr).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = shabGenerator.generate(
                inh -> inh
                        .seqNr(150L)
                        .publArt("1")
                        .shabDat(LocalDate.of(2024, 3, 4))
                        .inhSeqNr(inhSeqNr)
                        .zeiSeqNr(zeichenSeqNr)
                        .zeiTyp(zeichenTyp)
                        .bewSeqNr(null)
                        .bewTyp(null)
                        .dm(LocalDate.of(2024, 4, 30)));

        // When
        stepUnderTest.createNewPreziusEntity(shab);

        // Then
        assertThat(registrationChangeLogJpaRepository.count()).isZero();
    }

    @Test
    void createNewPreziusEntity_whenMarkRegistrationDoesNotExist_thenIgnore() {
        // Given
        final long inhSeqNr = 100L;
        final long zeichenSeqNr = 200L;
        final int zeichenTyp = 1;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhSeqNr)));
        storageHelper.store(zeichenGenerator.generate(zeichen -> zeichen.seqNr(zeichenSeqNr).typ(zeichenTyp)));
        final var shab = shabGenerator.generate(
                inh -> inh
                        .seqNr(150L)
                        .publArt("1")
                        .shabDat(LocalDate.of(2024, 3, 4))
                        .inhSeqNr(inhSeqNr)
                        .zeiSeqNr(zeichenSeqNr)
                        .zeiTyp(zeichenTyp)
                        .bewSeqNr(null)
                        .bewTyp(null)
                        .dm(LocalDate.of(2024, 4, 30)));

        // When
        stepUnderTest.createNewPreziusEntity(shab);

        // Then
        assertThat(registrationChangeLogJpaRepository.count()).isZero();
    }

    @Test
    void createNewPreziusEntity_whenLicenceRegistrationDoesNotExist_thenIgnore() {
        // Given
        final long inhSeqNr = 100L;
        final long bewilligungSeqNr = 300L;
        final int bewilligungTyp = 3;
        storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhSeqNr)));
        final var shab = shabGenerator.generate(
                inh -> inh
                        .seqNr(150L)
                        .publArt("1")
                        .shabDat(LocalDate.of(2024, 3, 4))
                        .inhSeqNr(inhSeqNr)
                        .bewSeqNr(bewilligungSeqNr)
                        .bewTyp(bewilligungTyp)
                        .zeiSeqNr(null)
                        .zeiTyp(null)
                        .dm(LocalDate.of(2024, 4, 30)));

        // When
        stepUnderTest.createNewPreziusEntity(shab);

        // Then
        assertThat(registrationChangeLogJpaRepository.count()).isZero();

    }

    @Test
    void createNewPreziusEntity_whenMarkRegistration_thenChangedOnIsZeichenEintrag() {
        final var eintrag = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate(z -> z.eintrag(eintrag));
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("1")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(eintrag);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(eintrag.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(eintrag.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenLicenseRegistration_thenChangedOnIsBewilligungEintrag() {
        final var eintrag = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var bewilligung = bewilligungGenerator.generate(b -> b.eintrag(eintrag).typ(3));
        storageHelper.store(legacyOwner);
        storageHelper.store(bewilligung);
        storageHelper.store(RegistrationGenerator.generateAsLicence(lr -> lr.shabSequenceNumber(bewilligung.getSeqNr()).licenceType(LicenceType.MELTERS_LICENCE)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("1")
                .bewSeqNr(bewilligung.getSeqNr())
                .bewTyp(bewilligung.getTyp())
                .zeiSeqNr(null)
                .zeiTyp(null)
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(eintrag);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(eintrag.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(eintrag.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenRenewal_thenChangedOnIsShabErneuDat() {
        final var erneuDat = LocalDate.of(2030, 3, 16);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate();
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("2")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .erneuDat(erneuDat)
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(erneuDat);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(erneuDat.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(erneuDat.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenRenewalAndShabErneuDatIsNull_thenChangedOnIsShabDat() {
        final var shabDat = LocalDate.of(2026, 4, 4);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate();
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("2")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(shabDat);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(shabDat.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(shabDat.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenMarkDeletion_thenChangedOnIsZeichenGeloescht() {
        final var geloescht = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate(z -> z.geloescht(geloescht));
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("3")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(geloescht);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(geloescht.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(geloescht.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenLicenseDeletion_thenChangedOnIsBewilligungGeloescht() {
        final var geloescht = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var bewilligung = bewilligungGenerator.generate(b -> b.geloescht(geloescht).typ(3));
        storageHelper.store(legacyOwner);
        storageHelper.store(bewilligung);
        storageHelper.store(RegistrationGenerator.generateAsLicence(lr -> lr.shabSequenceNumber(bewilligung.getSeqNr()).licenceType(LicenceType.MELTERS_LICENCE)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("3")
                .bewSeqNr(bewilligung.getSeqNr())
                .bewTyp(bewilligung.getTyp())
                .zeiSeqNr(null)
                .zeiTyp(null)
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(geloescht);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(geloescht.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(geloescht.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenMarkDeletion_thenChangedOnIsZeichenVerfallIfGeloeschtIsNull() {
        final var verfall = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate(z -> z.verfall(verfall).geloescht(null));
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("3")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(verfall);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(verfall.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(verfall.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenLicenseDeletion_thenChangedOnIsBewilligungVerfallIfGeloeschtIsNull() {
        final var verfall = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var bewilligung = bewilligungGenerator.generate(b -> b.verfall(verfall).geloescht(null).typ(3));
        storageHelper.store(legacyOwner);
        storageHelper.store(bewilligung);
        storageHelper.store(RegistrationGenerator.generateAsLicence(lr -> lr.shabSequenceNumber(bewilligung.getSeqNr()).licenceType(LicenceType.MELTERS_LICENCE)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("3")
                .bewSeqNr(bewilligung.getSeqNr())
                .bewTyp(bewilligung.getTyp())
                .zeiSeqNr(null)
                .zeiTyp(null)
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(verfall);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(verfall.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(verfall.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenTransferOfMark_thenChangedOnIsShabGueltAb() {
        final var gueltAb = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var bewilligung = bewilligungGenerator.generate(b -> b.typ(3).geloescht(null));
        storageHelper.store(legacyOwner);
        storageHelper.store(bewilligung);
        storageHelper.store(RegistrationGenerator.generateAsLicence(lr -> lr.shabSequenceNumber(bewilligung.getSeqNr()).licenceType(LicenceType.MELTERS_LICENCE)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("5")
                .bewSeqNr(bewilligung.getSeqNr())
                .bewTyp(bewilligung.getTyp())
                .zeiSeqNr(null)
                .zeiTyp(null)
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .gueltAb(gueltAb)
                .shabDat(LocalDate.of(2026, 4, 4)));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(gueltAb);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(gueltAb.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(gueltAb.atStartOfDay());
    }

    @Test
    void createNewPreziusEntity_whenTransferOfMarkAndShabGueltAbIsNull_thenChangedOnIsShabDat() {
        final var shabDat = LocalDate.of(2026, 4, 17);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var bewilligung = bewilligungGenerator.generate(b -> b.typ(3).geloescht(null));
        storageHelper.store(legacyOwner);
        storageHelper.store(bewilligung);
        storageHelper.store(RegistrationGenerator.generateAsLicence(lr -> lr.shabSequenceNumber(bewilligung.getSeqNr()).licenceType(LicenceType.MELTERS_LICENCE)));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("5")
                .bewSeqNr(bewilligung.getSeqNr())
                .bewTyp(bewilligung.getTyp())
                .zeiSeqNr(null)
                .zeiTyp(null)
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .gueltAb(null)
                .shabDat(shabDat));

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr())).stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(shabDat);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(shabDat.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(shabDat.atStartOfDay());
    }

    private void testCreateNewPreziusEntity(final Long zeiSeqNr, final Integer zeiTyp, final Long bewSeqNr, final Integer bewTyp, final Long zukKmNr, final boolean hasEntity) {
        // Given
        final long inhSeqNr = 100L;
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhSeqNr)));
        if (zeiSeqNr != null) {
            storageHelper.store(zeichenGenerator.generate(zeichen -> zeichen.seqNr(zeiSeqNr).typ(zeiTyp)));
            storageHelper.store(RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeiSeqNr).markType(MarkType.RESPONSIBILITY_MARK)));
        }
        if (bewSeqNr != null) {
            storageHelper.store(bewilligungGenerator.generate(bewilligung -> bewilligung.seqNr(bewSeqNr).typ(bewTyp)));
            storageHelper.store(RegistrationGenerator.generateAsLicence(lr -> lr.shabSequenceNumber(bewSeqNr).licenceType(LicenceType.MELTERS_LICENCE)));
        }
        final long seqNr = 150L;
        final String publArt = "1";
        final LocalDate shabDat = LocalDate.of(2024, 3, 4);
        final LocalDate dm = LocalDate.of(2024, 4, 30);
        final var shab = shabGenerator.generate(
                inh -> inh
                        .seqNr(seqNr)
                        .publArt(publArt)
                        .shabDat(shabDat)
                        .inhSeqNr(inhSeqNr)
                        .zeiSeqNr(zeiSeqNr)
                        .zeiTyp(zeiTyp)
                        .bewSeqNr(bewSeqNr)
                        .bewTyp(bewTyp)
                        .dm(dm)
                        .zukKmNr(zukKmNr));

        // When
        stepUnderTest.createNewPreziusEntity(shab);

        // Then
        final var registrationChangeLogs = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(seqNr));

        if (hasEntity) {
            final var foundRegistrationChangeLog = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(seqNr)).stream().findFirst().orElseThrow();
            assertThat(foundRegistrationChangeLog.getLegacyShabSequenceNumber()).isEqualTo(seqNr);
            assertThat(foundRegistrationChangeLog.getChangeType()).isEqualTo(RegistrationChangeType.REGISTRATION);
            assertThat(foundRegistrationChangeLog.getLegacyInhaberJnCompositeKey()).isNull();
            assertThat(foundRegistrationChangeLog.getOldLegacyOwnerId()).isEqualTo(legacyOwner.getId());
            assertThat(foundRegistrationChangeLog.getOldBusinessPartnerId()).isNull();
            assertThat(foundRegistrationChangeLog.getOldBusinessPartnerName()).isNull();
        } else {
            assertThat(registrationChangeLogs).isEmpty();
        }
    }

    @Test
    void synchronizeBatch_whenCalled_thenUpdateChangedOnOfRegistrationChangeLog() {
        final var eintrag = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate(z -> z.eintrag(eintrag));
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        final var registration = RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("1")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2020, 5, 5)));
        storageHelper.store(shab);
        final var registrationChangelog = RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changedOn(LocalDate.of(2020, 5, 5))
                .registration(registration)
                .changeType(RegistrationChangeType.REGISTRATION)
                .legacyShabSequenceNumber(shab.getSeqNr()));
        storageHelper.store(registrationChangelog);

        stepUnderTest.synchronizeBatch(List.of(shab.getSeqNr()));

        final var foundRegistrationChangeLogs = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr()));
        final var foundRegistrationChangeLog = foundRegistrationChangeLogs.stream().findFirst().orElseThrow();
        assertThat(foundRegistrationChangeLogs).hasSize(1);
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(eintrag);
        assertThat(foundRegistrationChangeLog.getCreatedAt()).isEqualTo(eintrag.atStartOfDay());
        assertThat(foundRegistrationChangeLog.getModifiedAt()).isEqualTo(eintrag.atStartOfDay());
    }

    @Test
    void givenExistingChangeLogAndChangedPublicationType_whenSynchronizing_thenUpdateChangeTypeAndDate() {
        final var deletedOn = LocalDate.of(2026, 3, 31);
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L)));
        final var zeichen = storageHelper.store(zeichenGenerator.generate(z -> z.geloescht(deletedOn)));
        final var registration = storageHelper.store(RegistrationGenerator.generateAsMark(
                mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var shab = storageHelper.store(shabGenerator.generate(s -> s
                .seqNr(300L)
                .publArt("3")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4))));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changedOn(LocalDate.of(2026, 2, 1))
                .registration(registration)
                .changeType(RegistrationChangeType.RENEWAL)
                .legacyShabSequenceNumber(shab.getSeqNr())));

        stepUnderTest.synchronizeBatch(List.of(shab.getSeqNr()));

        final var foundRegistrationChangeLog = registrationChangeLogJpaRepository
                .getByLegacyShabSequenceNumberIn(List.of(shab.getSeqNr()))
                .stream()
                .findFirst()
                .orElseThrow();
        assertThat(foundRegistrationChangeLog.getChangeType()).isEqualTo(RegistrationChangeType.DELETION);
        assertThat(foundRegistrationChangeLog.getChangedOn()).isEqualTo(deletedOn);
    }

    @Test
    void createNewPreziusEntity_whenDeletionAlreadyExists_thenNoDuplicateCreated() {
        final var geloescht = LocalDate.of(2026, 3, 31);
        final var legacyOwner = LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(100L));
        final var zeichen = zeichenGenerator.generate(z -> z.geloescht(geloescht));
        storageHelper.store(legacyOwner);
        storageHelper.store(zeichen);
        final var registration = RegistrationGenerator.generateAsMark(mr -> mr.shabSequenceNumber(zeichen.getSeqNr()).markType(MarkType.RESPONSIBILITY_MARK));
        final var shab = shabGenerator.generate(ihn -> ihn
                .publArt("3")
                .zeiSeqNr(zeichen.getSeqNr())
                .zeiTyp(zeichen.getTyp())
                .inhSeqNr(legacyOwner.getLegacySequenceNumber())
                .shabDat(LocalDate.of(2026, 4, 4)));
        storageHelper.store(shab);
        final var existingDeletion = RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changedOn(geloescht)
                .registration(registration)
                .changeType(RegistrationChangeType.DELETION)
                .legacyShabSequenceNumber(shab.getSeqNr()));
        storageHelper.store(existingDeletion);

        stepUnderTest.createNewPreziusEntity(shab);

        final var foundChangeLogs = registrationChangeLogJpaRepository.getByRegistrationId(registration.getId());
        assertThat(foundChangeLogs).hasSize(1);
    }
}
