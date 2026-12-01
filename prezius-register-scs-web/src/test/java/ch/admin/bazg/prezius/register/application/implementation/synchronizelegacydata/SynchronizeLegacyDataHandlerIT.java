package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.config.FeatureFlags;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecution;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecutionGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwner;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.LicenceRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static ch.admin.bazg.prezius.common.domain.register.LicenceType.ASSAYER_LICENCE;
import static ch.admin.bazg.prezius.common.domain.register.LicenceType.MELTERS_LICENCE;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.COLLECTIVE_RESPONSIBILITY_MARK;
import static ch.admin.bazg.prezius.common.domain.register.MarkType.INDIVIDUAL_MELTERS_MARK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeLegacyDataHandlerIT extends ITBase {

    private final SynchronizeLegacyDataHandler handlerUnderTest;

    @Test
    //@SuppressWarnings("unchecked")
    void whenPrezius3_0DisabledAndBothBatchesRunSuccessfully_thenAllEntitiesHaveBeenCreatedAndUpdatedShouldProcessAllBatchesSuccessfully() {
        // Given
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);

        final var lastExecutedOnBeforeTestRun = LocalDate.now().minusDays(1);

        // Set up LegacyDataSynchronizationExecution records for all entity types
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.INHABER).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.RAHMEN).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.MERKMAL).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.BEWILLIGUNG).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.ZEICHEN).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.ZU_MERKMAL).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.SHAB).lastExecutedOn(lastExecutedOnBeforeTestRun)));
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(e -> e.legacyEntity(LegacyEntityTable.INHABER_JN).lastExecutedOn(lastExecutedOnBeforeTestRun)));

        // Create already existing legacy objects in target database
        final var existingLegacyOwner = storageHelper.store(
                LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(1L).name("Inhaber 1 - not updated").modifiedAt(LocalDateTime.now().minusDays(34))));
        final var existingMarkFrame = storageHelper.store(
                MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(1L).remark("Rahmen 1 - not updated")));
        final var existingMarkDescriptor = storageHelper.store(
                MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(1L).remark("Merkmal 1 - not updated")));
        final var existingMarkRegistration = storageHelper.store(
                RegistrationGenerator.generateAsMark(r -> r.shabSequenceNumber(1L).markType(COLLECTIVE_RESPONSIBILITY_MARK).remark("Merkmal 1 - not updated").modifiedAt(LocalDateTime.now().minusDays(34))));
        final var existingLicenceRegistration = storageHelper.store(
                RegistrationGenerator.generateAsLicence(a -> a.shabSequenceNumber(1L).licenceType(ASSAYER_LICENCE).remark("Bewilligung 1 - not updated").modifiedAt(LocalDateTime.now().minusDays(34))));
        storageHelper.store(MarkDescriptorToMarkRegistration.createFromLegacyData(existingMarkDescriptor, existingMarkRegistration, LocalDate.now().minusDays(56)));
        storageHelper.store(MarkFrameToMarkRegistration.createFromLegacyData(existingMarkFrame, existingMarkRegistration, LocalDate.now().minusDays(56)));

        // Create legacy objects in source database that should be synchronized
        final var storedInhaber = this.generateInhaber(existingLegacyOwner.getLegacySequenceNumber());
        final var storedRahmen = this.generateRahmen(existingMarkFrame.getLegacySequenceNumber());
        final var storedMerkmale = this.generateMerkmal(existingMarkDescriptor.getLegacySequenceNumber());
        final var storedBewilligungen = this.generateBewilligungen(new BewilligungCompositeKey(existingLicenceRegistration.getShabSequenceNumber(), 2), new BewilligungCompositeKey(2L, 3), storedInhaber);
        final var storedZeichen = this.generateZeichen(new ZeichenCompositeKey(existingMarkRegistration.getShabSequenceNumber(), 1), new ZeichenCompositeKey(1L, 2), storedInhaber);
        final var storedZuMerkmale = this.generateZuMerkmale(storedMerkmale, storedZeichen);
        final var storedZuRahmen = this.generateZuRahmen(storedRahmen, storedZeichen);
        final var storedShabs = this.generateShab(existingMarkRegistration.getShabSequenceNumber(), existingLicenceRegistration.getShabSequenceNumber(), existingLegacyOwner.getLegacySequenceNumber());
        final var inhaberJn = this.generateInhaberJn(existingLegacyOwner.getLegacySequenceNumber());

        // When
        handlerUnderTest.process();
        
        // Then
        final var storedLegacyOwners = this.assertInhaberAndLegacyOwnersAreSynchronized(storedInhaber);
        this.assertRahmenAndLegacyOwnersAreSynchronized(storedRahmen);
        this.assertMerkmalAndMarkDescriptorsAreSynchronized(storedMerkmale);
        this.assertBewilligungSynchronized(storedBewilligungen, List.of(ASSAYER_LICENCE, MELTERS_LICENCE), storedLegacyOwners);
        // two synchronized licences and one newly created from INDIVIDUAL_MELTERS_MARK
        this.assertZeichenAndMarkRegistrationsAreSynchronized(storedZeichen, List.of(COLLECTIVE_RESPONSIBILITY_MARK, INDIVIDUAL_MELTERS_MARK), storedLegacyOwners);
        this.assertZuMerkmalAndMarkDescriptorToMarkRegistrationsAreSynchronized(storedZuMerkmale);
        this.assertZuRahmenAndMarkFrameToMarkRegistrationsAreSynchronized(storedZuRahmen);
        this.assertShabSynchronized(storedShabs);
        this.assertInhaberJnSynchronized(inhaberJn);
        
        this.assertThatLastExecutedOnForGivenEntitiesIsToday(List.of(
                LegacyEntityTable.INHABER,
                LegacyEntityTable.RAHMEN,
                LegacyEntityTable.MERKMAL,
                LegacyEntityTable.ZEICHEN,
                LegacyEntityTable.BEWILLIGUNG,
                LegacyEntityTable.ZU_MERKMAL,
                LegacyEntityTable.ZU_RAHMEN,
                LegacyEntityTable.SHAB,
                LegacyEntityTable.INHABER_JN
                ));

        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
    }

    private List<Inhaber> generateInhaber(final long inhaberSeqNr1) {
        final var inhaber1 = storageHelper.store(inhaberGenerator.generate(i -> i.seqNr(inhaberSeqNr1)
                                                                                 .name("Inhaber 1 - Updated")
                                                                                 .dm(LocalDate.now())));
        final var inhaber2 = storageHelper.store(inhaberGenerator.generate(i -> i.seqNr(2L)
                                                                                 .name("Inhaber 2 - New")
                                                                                 .dm(LocalDate.now())));
        return List.of(inhaber1, inhaber2);
    }

    private List<Rahmen> generateRahmen(final long rahmenSeqNr1) {
        final var rahmen1 = storageHelper.store(rahmenGenerator.generate(i -> i.seqNr(rahmenSeqNr1)
                                                                               .bemerkung("Rahmen 1 - Updated")
                                                                               .dm(LocalDate.now()))); // This one will update existing record
        final var rahmen2 = storageHelper.store(rahmenGenerator.generate(i -> i.seqNr(2L)
                                                                               .bemerkung("Rahmen 2 - New")
                                                                               .dm(LocalDate.now()))); // This is new
        return List.of(rahmen1, rahmen2);
    }

    private List<Merkmal> generateMerkmal(final long merkmalSeqNr1) {
        final var merkmal1 = storageHelper.store(merkmalGenerator.generate(i -> i.seqNr(merkmalSeqNr1)
                                                                                 .bemerkung("Merkmal 1 - Updated")
                                                                                 .dm(LocalDate.now())));
        final var merkmal2 = storageHelper.store(merkmalGenerator.generate(i -> i.seqNr(2L)
                                                                                 .bemerkung("Merkmal 2 - New")
                                                                                 .dm(LocalDate.now())));
        return List.of(merkmal1, merkmal2);
    }

    private List<Bewilligung> generateBewilligungen(final BewilligungCompositeKey bewilligungId1, final BewilligungCompositeKey bewilligungId2, final List<Inhaber> storedInhaber) {
        final var bewilligung1 = storageHelper.store(bewilligungGenerator.generate(b -> b
                .seqNr(bewilligungId1.seqNr())
                .typ(bewilligungId1.typ())
                .inhSeqNr(storedInhaber.getFirst().getSeqNr())
                .eingang(LocalDate.now().minusDays(1))
                .dm(LocalDate.now())));
        final var bewilligung2 = storageHelper.store(bewilligungGenerator.generate(b -> b
                .seqNr(bewilligungId2.seqNr())
                .typ(bewilligungId2.typ())
                .inhSeqNr(storedInhaber.get(1).getSeqNr())
                .eingang(LocalDate.now().minusDays(2))
                .dm(LocalDate.now())));
        return List.of(bewilligung1, bewilligung2);
    }

    private List<Zeichen> generateZeichen(final ZeichenCompositeKey zeichenId1, final ZeichenCompositeKey zeichenId2, final List<Inhaber> storedInhaber) {
        final var zeichen1 = storageHelper.store(zeichenGenerator.generate(b -> b
                .seqNr(zeichenId1.seqNr())
                .typ(zeichenId1.typ())
                .kM(1)
                .inhSeqNr(storedInhaber.getFirst().getSeqNr())
                .eingang(LocalDate.now().minusDays(1))
                .dm(LocalDate.now())));
        final var zeichen2 = storageHelper.store(zeichenGenerator.generate(b -> b
                .seqNr(zeichenId2.seqNr())
                .typ(zeichenId2.typ())
                .inhSeqNr(storedInhaber.get(1).getSeqNr())
                .eingang(LocalDate.now().minusDays(2))
                .dm(LocalDate.now())));
        return List.of(zeichen1, zeichen2);
    }

    private List<ZuMerkmal> generateZuMerkmale(final List<Merkmal> storedMerkmale, final List<Zeichen> storedZeichen) {
        final var zuMerkmal1 = storageHelper.store(zuMerkmalGenerator.generate(b -> b
                        .zeiSeqNr(storedZeichen.getFirst().getSeqNr())
                        .mrkSeqNr(storedMerkmale.getFirst().getSeqNr())
                        .zeiTyp(storedZeichen.getFirst().getTyp())
                        .dc(LocalDate.now())));
        final var zuMerkmal2 = storageHelper.store(zuMerkmalGenerator.generate(b -> b
                        .zeiSeqNr(storedZeichen.get(1).getSeqNr())
                        .mrkSeqNr(storedMerkmale.get(1).getSeqNr())
                        .zeiTyp(storedZeichen.get(1).getTyp())
                        .dc(LocalDate.now())));
        return List.of(zuMerkmal1, zuMerkmal2);
    }

    private List<ZuRahmen> generateZuRahmen(final List<Rahmen> storedRahmen, final List<Zeichen> storedZeichen) {
        final var zuRahmen1 = storageHelper.store(zuRahmenGenerator.generate(b -> b
                .zeiSeqNr(storedZeichen.getFirst().getSeqNr())
                .ramSeqNr(storedRahmen.getFirst().getSeqNr())
                .zeiTyp(storedZeichen.getFirst().getTyp())
                .dc(LocalDate.now())));
        final var zuRahmen2 = storageHelper.store(zuRahmenGenerator.generate(b -> b
                .zeiSeqNr(storedZeichen.get(1).getSeqNr())
                .ramSeqNr(storedRahmen.get(1).getSeqNr())
                .zeiTyp(storedZeichen.get(1).getTyp())
                .dc(LocalDate.now())));
        return List.of(zuRahmen1, zuRahmen2);
    }

    private List<Shab> generateShab(final long zeiSeqNr, final long bewSeqNr, final long inhaberSeqNr) {
        final var date = LocalDate.now();
        final var shab1 = storageHelper.store(shabGenerator.generate(shab -> shab
                .zeiSeqNr(zeiSeqNr)
                .zeiTyp(1)
                .bewSeqNr(null)
                .bewTyp(null)
                .inhSeqNr(inhaberSeqNr)
                .shabDat(date)
                .erneuDat(date)
                .gueltAb(date)
                .dm(date)));
        final var shab2 = storageHelper.store(shabGenerator.generate(shab -> shab
                .zeiSeqNr(null)
                .zeiTyp(null)
                .bewSeqNr(bewSeqNr)
                .bewTyp(2)
                .inhSeqNr(inhaberSeqNr)
                .shabDat(date)
                .erneuDat(date)
                .gueltAb(date)
                .dm(date)));
        return Stream.of(shab1, shab2).sorted(Comparator.comparing(Shab::getSeqNr)).toList();
    }

    private InhaberJn generateInhaberJn(final long inhaberSeqNr) {
        return storageHelper.store(inhaberJnGenerator.generate(inhaberJn -> inhaberJn
                .jnNotes("UPDATE NEU ADRESSE")
                .jnDateTime(LocalDate.now().atStartOfDay())
                .seqNr(inhaberSeqNr)));
    }

    private List<LegacyOwner> assertInhaberAndLegacyOwnersAreSynchronized(final List<Inhaber> sortedInhabers) {
        final List<LegacyOwner> sortedStoredLegacyOwners = legacyOwnerJpaRepository.findAll().stream().sorted(Comparator.comparing(LegacyOwner::getLegacySequenceNumber)).toList();
        assertThat(sortedStoredLegacyOwners).hasSize(sortedInhabers.size());
        IntStream.range(0, sortedInhabers.size()).forEach(index -> {
            assertThat(sortedStoredLegacyOwners.get(index).getLegacySequenceNumber())
                    .isEqualTo(sortedInhabers.get(index).getSeqNr());
            assertThat(sortedStoredLegacyOwners.get(index).getName()).isEqualTo(sortedInhabers.get(index).getName());
            assertThat(sortedStoredLegacyOwners.get(index).getModifiedAt()).isEqualTo(sortedInhabers.get(index).getDm().atStartOfDay());
        });
        return sortedStoredLegacyOwners;
    }

    private void assertRahmenAndLegacyOwnersAreSynchronized(final List<Rahmen> sortedRahmen) {
        final List<MarkFrame> sortedStoredMarkFrames = markFrameJpaRepository.findAll().stream().sorted(Comparator.comparing(MarkFrame::getLegacySequenceNumber)).toList();
        assertThat(sortedStoredMarkFrames).hasSize(sortedRahmen.size());
        IntStream.range(0, sortedRahmen.size()).forEach(index -> {
            assertThat(sortedStoredMarkFrames.get(index).getLegacySequenceNumber())
                    .isEqualTo(sortedRahmen.get(index).getSeqNr());
            assertThat(sortedStoredMarkFrames.get(index).getRemark()).isEqualTo(sortedRahmen.get(index).getBemerkung());
            assertThat(sortedStoredMarkFrames.get(index).getModifiedAt()).isEqualTo(sortedRahmen.get(index).getDm().atStartOfDay());
        });
    }

    private void assertMerkmalAndMarkDescriptorsAreSynchronized(final List<Merkmal> sortedMerkmal) {
        final List<MarkDescriptor> sortedStoredMarkDescriptors = markDescriptorJpaRepository.findAll().stream().sorted(Comparator.comparing(MarkDescriptor::getLegacySequenceNumber)).toList();
        assertThat(sortedStoredMarkDescriptors).hasSize(sortedMerkmal.size());
        IntStream.range(0, sortedMerkmal.size()).forEach(index -> {
            assertThat(sortedStoredMarkDescriptors.get(index).getLegacySequenceNumber())
                    .isEqualTo(sortedMerkmal.get(index).getSeqNr());
            assertThat(sortedStoredMarkDescriptors.get(index).getRemark()).isEqualTo(sortedMerkmal.get(index).getBemerkung());
            assertThat(sortedStoredMarkDescriptors.get(index).getModifiedAt()).isEqualTo(sortedMerkmal.get(index).getDm().atStartOfDay());
        });
    }

    private void assertZeichenAndMarkRegistrationsAreSynchronized(final List<Zeichen> sortedZeichen, final List<MarkType> expectedMarkTypes, final List<LegacyOwner> expectedLegacyOwners) {
        final List<MarkRegistration> sortedStoredMarkRegistrations = markRegistrationJpaRepository.findAll().stream().sorted(Comparator.comparing(MarkRegistration::getShabSequenceNumber)).toList();
        assertThat(sortedStoredMarkRegistrations).hasSize(sortedZeichen.size());
        IntStream.range(0, sortedZeichen.size()).forEach(index -> {
            assertThat(sortedStoredMarkRegistrations.get(index).getShabSequenceNumber()).isEqualTo(sortedZeichen.get(index).getSeqNr());
            assertThat(sortedStoredMarkRegistrations.get(index).getMarkType()).isEqualTo(expectedMarkTypes.get(index));
            assertThat(sortedStoredMarkRegistrations.get(index).getAppliedOn()).isEqualTo(sortedZeichen.get(index).getEingang());
            assertThat(sortedStoredMarkRegistrations.get(index).getLegacyOwner().getId()).isEqualTo(expectedLegacyOwners.get(index).getId());
            assertThat(sortedStoredMarkRegistrations.get(index).getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
        });
    }

    private void assertZuMerkmalAndMarkDescriptorToMarkRegistrationsAreSynchronized(final List<ZuMerkmal> sortedMerkmale) {
        final List<MarkDescriptorToMarkRegistration> sortedStoredConnectionEntities = markDescriptorToMarkRegistrationJpaRepository.getAllWithEagerlyFetchedObjects().stream().sorted(Comparator.comparing(e -> e.getMarkRegistration().getShabSequenceNumber())).toList();
        assertThat(sortedStoredConnectionEntities).hasSize(sortedMerkmale.size());
        IntStream.range(0, sortedMerkmale.size()).forEach(index -> {
            assertThat(sortedStoredConnectionEntities.get(index).getMarkDescriptor().getLegacySequenceNumber()).isEqualTo(sortedMerkmale.get(index).getMrkSeqNr());
            assertThat(sortedStoredConnectionEntities.get(index).getMarkRegistration().getShabSequenceNumber()).isEqualTo(sortedMerkmale.get(index).getZeiSeqNr());
            assertThat(sortedStoredConnectionEntities.get(index).getModifiedAt()).isEqualTo(sortedMerkmale.get(index).getDc().atStartOfDay());
            assertThat(sortedStoredConnectionEntities.get(index).getCreatedAt()).isEqualTo(sortedMerkmale.get(index).getDc().atStartOfDay());
        });
    }

    private void assertZuRahmenAndMarkFrameToMarkRegistrationsAreSynchronized(final List<ZuRahmen> sortedRahmen) {
        final List<MarkFrameToMarkRegistration> sortedStoredConnectionEntities = markFrameToMarkRegistrationJpaRepository.getAllWithEagerlyFetchedObjects().stream().sorted(Comparator.comparing(e -> e.getMarkRegistration().getShabSequenceNumber())).toList();
        assertThat(sortedStoredConnectionEntities).hasSize(sortedRahmen.size());
        IntStream.range(0, sortedRahmen.size()).forEach(index -> {
            assertThat(sortedStoredConnectionEntities.get(index).getMarkFrame().getLegacySequenceNumber()).isEqualTo(sortedRahmen.get(index).getRamSeqNr());
            assertThat(sortedStoredConnectionEntities.get(index).getMarkRegistration().getShabSequenceNumber()).isEqualTo(sortedRahmen.get(index).getZeiSeqNr());
            assertThat(sortedStoredConnectionEntities.get(index).getModifiedAt()).isEqualTo(sortedRahmen.get(index).getDc().atStartOfDay());
            assertThat(sortedStoredConnectionEntities.get(index).getCreatedAt()).isEqualTo(sortedRahmen.get(index).getDc().atStartOfDay());
        });
    }

    private void assertBewilligungSynchronized(final List<Bewilligung> sortedBewilligungen, final List<LicenceType> expectedLincenceTypes, final List<LegacyOwner> expectedLegacyOwners) {
        final List<LicenceRegistration> sortedStoredLicenceRegistrations = licenceRegistrationJpaRepository.findAll().stream().sorted(Comparator.comparing(LicenceRegistration::getShabSequenceNumber)).toList();
        assertThat(sortedStoredLicenceRegistrations).hasSize(3);
        IntStream.range(0, sortedBewilligungen.size()).forEach(index -> {
            assertThat(sortedStoredLicenceRegistrations.get(index).getShabSequenceNumber()).isEqualTo(sortedBewilligungen.get(index).getSeqNr());
            assertThat(sortedStoredLicenceRegistrations.get(index).getLicenceType()).isEqualTo(expectedLincenceTypes.get(index));
            assertThat(sortedStoredLicenceRegistrations.get(index).getAppliedOn()).isEqualTo(sortedBewilligungen.get(index).getEingang());
            assertThat(sortedStoredLicenceRegistrations.get(index).getLegacyOwner().getId()).isEqualTo(expectedLegacyOwners.get(index).getId());
            assertThat(sortedStoredLicenceRegistrations.get(index).getModifiedAt()).isCloseTo(LocalDateTime.now(), within(10, ChronoUnit.SECONDS));
        });
    }

    private void assertShabSynchronized(final List<Shab> storedShabs) {
        final List<RegistrationChangeLog> storedRegistrationChangeLog = registrationChangeLogJpaRepository.findAll().stream().filter(
                rcl -> rcl.getLegacyShabSequenceNumber() != null).sorted(Comparator.comparing(RegistrationChangeLog::getLegacyShabSequenceNumber)).toList();
        assertThat(storedRegistrationChangeLog).hasSize(storedRegistrationChangeLog.size());
        IntStream.range(0, storedRegistrationChangeLog.size()).forEach(index -> {
            assertThat(storedRegistrationChangeLog.get(index).getLegacyShabSequenceNumber()).isEqualTo(storedShabs.get(index).getSeqNr());
            assertThat(storedRegistrationChangeLog.get(index).getChangedOn()).isEqualTo(storedShabs.get(index).getShabDat());
        });
    }

    private void assertInhaberJnSynchronized(final InhaberJn inhaberJn) {
        final List<RegistrationChangeLog> storedRegistrationChangeLog = registrationChangeLogJpaRepository.findAll().stream().filter(
                rcl -> rcl.getLegacyInhaberJnCompositeKey() != null).toList();
        assertThat(storedRegistrationChangeLog).hasSize(2);
        IntStream.range(0, storedRegistrationChangeLog.size()).forEach(index -> {
            assertThat(storedRegistrationChangeLog.get(index).getLegacyInhaberJnCompositeKey()).isEqualTo(
                    new InhaberJnCompositeKey(inhaberJn.getJnNotes(), inhaberJn.getJnDateTime(), inhaberJn.getSeqNr()).asString());
            assertThat(storedRegistrationChangeLog.get(index).getChangedOn()).isEqualTo(inhaberJn.getJnDateTime().toLocalDate());
        });
    }

    private void assertThatLastExecutedOnForGivenEntitiesIsToday(final List<LegacyEntityTable> legacyEntityTables) {
        legacyEntityTables.stream()
                .map(legacyEntityTable -> legacyDataSynchronizationExecutionJpaRepository.findByLegacyEntity(legacyEntityTable).orElseThrow())
                .map(LegacyDataSynchronizationExecution::getLastExecutedOn)
                .forEach(lastExecutedOn -> assertThat(lastExecutedOn).isToday());
    }
}