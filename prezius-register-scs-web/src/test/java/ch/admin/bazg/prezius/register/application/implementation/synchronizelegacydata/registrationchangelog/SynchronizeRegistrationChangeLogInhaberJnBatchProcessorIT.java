package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.LegacyDataSynchronizationExecutionGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.LegacyEntityTable;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeRegistrationChangeLogInhaberJnBatchProcessorIT extends ITBase {

    private final SynchronizeRegistrationChangeLogInhaberJnBatchProcessor batchProcessorUnderTest;

    @MockitoSpyBean
    private SynchronizeRegistrationChangeLogInhaberJnStep synchronizeRegistrationChangeLogInhaberJnStep;

    @Test
    void fetchIdList_whenCalled_thenUpdateLastExecuted() {
        // Given
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn ->
                inhaberJn.seqNr(9999L).jnDateTime(LocalDateTime.of(2025, 4, 30, 12, 20)).jnNotes("UPDATE NEU ADRESSE")));
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn ->
                inhaberJn.seqNr(3L).jnDateTime(LocalDateTime.of(2025, 5, 1, 12, 20)).jnNotes("UPDATE NEU ADRESSE")));
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn ->
                inhaberJn.seqNr(678L).jnDateTime(LocalDateTime.of(2025, 5, 2, 12, 20)).jnNotes("UPDATE NEU ADRESSE")));
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn ->
                inhaberJn.seqNr(1459L).jnDateTime(LocalDateTime.of(2025, 5, 3, 12, 20)).jnNotes("UPDATE NEU ADRESSE")));
        final var lastExecutedOn = LocalDate.of(2025, 5, 1);
        storageHelper.store(LegacyDataSynchronizationExecutionGenerator.generate(le -> le.legacyEntity(LegacyEntityTable.INHABER_JN).lastExecutedOn(lastExecutedOn)));

        // When
        final var resultList = batchProcessorUnderTest.fetchIdList();

        // Then
        assertThat(resultList).extracting(InhaberJnCompositeKey::seqNr).containsExactly(3L, 678L, 1459L);
    }

    @Test
    void step_whenCalled_thenCallSynchronizeLegacyOwnerStep() {
        // Given
        final var ids = List.of(new InhaberJnCompositeKey("Notes1", LocalDateTime.now(), 400L), new InhaberJnCompositeKey("Notes2", LocalDateTime.now(), 600L));

        // When
        batchProcessorUnderTest.step().accept(ids);

        // Then
        verify(synchronizeRegistrationChangeLogInhaberJnStep).synchronizeBatch(ids);
    }

    @Test
    void getLegacyEntityName_returnInhaberJn() {
        assertThat(batchProcessorUnderTest.getLegacyEntityTable()).isEqualTo(LegacyEntityTable.INHABER_JN);
    }

    @Test
    void process_whenCalledWithSeveralRegistrations_thenCreateAllRegistrationChangeLogs() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.legacyOwner(legacyOwner)));
        storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.legacyOwner(legacyOwner)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l.legacyOwner(legacyOwner)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l.legacyOwner(legacyOwner)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(l -> l.legacyOwner(legacyOwner)));
        final var inhaberJn = storageHelper.store(inhaberJnGenerator.generate(ij -> ij.jnNotes("UPDATE ALT ADRESSE").seqNr(legacyOwner.getLegacySequenceNumber())));

        batchProcessorUnderTest.process(100, 1);

        final var registrationChangeLogs = registrationChangeLogJpaRepository.findAll();
        assertThat(registrationChangeLogs).hasSize(5);
        assertThat(registrationChangeLogs).extracting(RegistrationChangeLog::getLegacyInhaberJnCompositeKey).containsOnly(inhaberJn.getId().asString());
    }

    @Test
    void process_whenCalledWithExistingChangeLogs_thenDontCreateNewRegistrationChangeLogs() {
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate());
        final var registration1 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.legacyOwner(legacyOwner)));
        final var registration2 = storageHelper.store(RegistrationGenerator.generateAsMark(r -> r.legacyOwner(legacyOwner)));
        final var inhaberJn = storageHelper.store(inhaberJnGenerator.generate(ij -> ij.jnNotes("UPDATE ALT ADRESSE").seqNr(legacyOwner.getLegacySequenceNumber())));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.legacyInhaberJnCompositeKey(inhaberJn.getId().asString()).registration(registration1)));
        storageHelper.store(RegistrationChangeLogGenerator.generate(rcl -> rcl.legacyInhaberJnCompositeKey(inhaberJn.getId().asString()).registration(registration2)));

        batchProcessorUnderTest.process(100, 1);

        final var registrationChangeLogs = registrationChangeLogJpaRepository.findAll();
        assertThat(registrationChangeLogs).hasSize(2);
        assertThat(registrationChangeLogs).extracting(RegistrationChangeLog::getLegacyInhaberJnCompositeKey).containsOnly(inhaberJn.getId().asString());
        assertThat(registrationChangeLogs).extracting(rcl -> rcl.getRegistration().getId()).containsExactly(registration1.getId(), registration2.getId());
    }

}