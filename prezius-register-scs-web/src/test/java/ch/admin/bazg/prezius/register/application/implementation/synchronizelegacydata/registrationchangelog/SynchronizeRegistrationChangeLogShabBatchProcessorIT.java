package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecutionGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeRegistrationChangeLogShabBatchProcessorIT extends ITBase {

    private final SynchronizeRegistrationChangeLogShabBatchProcessor batchProcessorUnderTest;

    @MockitoSpyBean
    private SynchronizeRegistrationChangeLogShabStep synchronizeRegistrationChangeLogShabStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        storageHelper.store(shabGenerator.generate(shab -> shab.seqNr(9999L).dm(LocalDate.of(2025, 4, 30))));
        storageHelper.store(shabGenerator.generate(shab -> shab.seqNr(3L).dm(LocalDate.of(2025, 5, 1))));
        storageHelper.store(shabGenerator.generate(shab -> shab.seqNr(678L).dm(LocalDate.of(2025, 5, 2))));
        storageHelper.store(shabGenerator.generate(shab -> shab.seqNr(1459L).dm(LocalDate.of(2025, 5, 3))));
        final var lastExecutedOn = LocalDate.of(2025, 5, 1);
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.SHAB).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).isEqualTo(List.of(3L, 678L, 1459L));
    }

    @Test
    void step_whenCalled_thenCallSynchronizeLegacyOwnerStep() {
        // Given
        final var ids = List.of(1L, 2L);

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeRegistrationChangeLogShabStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnShab() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.SHAB);
    }

    @Test
    void step_whenExistingRegistrationChangeLogs_thenUpdateChangedOnForAllTypes() {
        // Given
        final var eintragDate = LocalDate.of(2026, 1, 15);
        final var erneuDat = LocalDate.of(2026, 2, 10);
        final var geloeschtDate = LocalDate.of(2026, 3, 20);
        final var gueltAb = LocalDate.of(2026, 4, 25);

        final var zeichenRegistration = zeichenGenerator.generate(z -> z.seqNr(2001L).typ(1).eintrag(eintragDate));
        final var zeichenDeletion = zeichenGenerator.generate(z -> z.seqNr(2003L).typ(1).geloescht(geloeschtDate));
        storageHelper.store(zeichenRegistration);
        storageHelper.store(zeichenDeletion);

        final var shabRegistration = shabGenerator.generate(s -> s.seqNr(1001L)
                .publArt("1")
                .zeiSeqNr(zeichenRegistration.getSeqNr()).zeiTyp(zeichenRegistration.getTyp())
                .bewSeqNr(null).bewTyp(null));
        final var shabRenewal = shabGenerator.generate(s -> s.seqNr(1002L)
                .publArt("2")
                .erneuDat(erneuDat).zeiSeqNr(null).zeiTyp(null).bewSeqNr(null).bewTyp(null));
        final var shabDeletion = shabGenerator.generate(s -> s.seqNr(1003L)
                .publArt("3")
                .zeiSeqNr(zeichenDeletion.getSeqNr()).zeiTyp(zeichenDeletion.getTyp())
                .bewSeqNr(null).bewTyp(null));
        final var shabTransfer = shabGenerator.generate(s -> s.seqNr(1004L)
                .publArt("5")
                .gueltAb(gueltAb).zeiSeqNr(null).zeiTyp(null).bewSeqNr(null).bewTyp(null));
        storageHelper.store(shabRegistration);
        storageHelper.store(shabRenewal);
        storageHelper.store(shabDeletion);
        storageHelper.store(shabTransfer);

        final var initialChangedOn = LocalDate.of(2020, 1, 1);
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changeType(RegistrationChangeType.REGISTRATION)
                .legacyShabSequenceNumber(shabRegistration.getSeqNr())
                .registration(RegistrationGenerator.generateAsMark())
                .changedOn(initialChangedOn)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changeType(RegistrationChangeType.RENEWAL)
                .legacyShabSequenceNumber(shabRenewal.getSeqNr())
                .registration(RegistrationGenerator.generateAsMark())
                .changedOn(initialChangedOn)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changeType(RegistrationChangeType.DELETION)
                .legacyShabSequenceNumber(shabDeletion.getSeqNr())
                .registration(RegistrationGenerator.generateAsMark())
                .changedOn(initialChangedOn)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl
                .changeType(RegistrationChangeType.TRANSFER_OF_MARK)
                .legacyShabSequenceNumber(shabTransfer.getSeqNr())
                .registration(RegistrationGenerator.generateAsMark())
                .changedOn(initialChangedOn)));

        // When
        batchProcessorUnderTest.step().accept(List.of(
                shabRegistration.getSeqNr(),
                shabRenewal.getSeqNr(),
                shabDeletion.getSeqNr(),
                shabTransfer.getSeqNr()));

        // Then
        final var allSeqNrs = List.of(
                shabRegistration.getSeqNr(),
                shabRenewal.getSeqNr(),
                shabDeletion.getSeqNr(),
                shabTransfer.getSeqNr());
        final var logs = registrationChangeLogJpaRepository.getByLegacyShabSequenceNumberIn(allSeqNrs);

        assertThat(logs).hasSize(4);
        assertThat(findChangedOn(logs, RegistrationChangeType.REGISTRATION)).isEqualTo(eintragDate);
        assertThat(findChangedOn(logs, RegistrationChangeType.RENEWAL)).isEqualTo(erneuDat);
        assertThat(findChangedOn(logs, RegistrationChangeType.DELETION)).isEqualTo(geloeschtDate);
        assertThat(findChangedOn(logs, RegistrationChangeType.TRANSFER_OF_MARK)).isEqualTo(gueltAb);
    }

    private LocalDate findChangedOn(final List<ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog> logs,
                                    final RegistrationChangeType changeType) {
        return logs.stream()
                   .filter(l -> l.getChangeType() == changeType)
                   .findFirst()
                   .orElseThrow()
                   .getChangedOn();
    }

}