package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.registrationchangelog;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.businesspartner.LegacyOwnerGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLog;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationChangeLogGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import ch.admin.bazg.prezius.register.domain.valueobjects.RegistrationChangeType;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeRegistrationChangeLogInhaberJnStepIT extends ITBase {

    @Autowired
    private SynchronizeRegistrationChangeLogInhaberJnStep stepUnderTest;

    @Test
    void fetchLegacyEntities_shouldReturnInhaberJnList() {
        // Given
        final var datetime = LocalDateTime.of(2025, 6, 5, 14, 53);
        final var compositeKey1 = new InhaberJnCompositeKey("test1", datetime.withSecond(10), 135L);
        final var compositeKey2 = new InhaberJnCompositeKey("test2", datetime.withSecond(20), 260L);
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn -> inhaberJn.jnNotes("test1").jnDateTime(datetime.withSecond(10)).seqNr(135L)));
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn -> inhaberJn.jnNotes("test2").jnDateTime(datetime.withSecond(20)).seqNr(260L)));
        storageHelper.store(inhaberJnGenerator.generate(inhaberJn -> inhaberJn.jnNotes("test3").jnDateTime(datetime.withSecond(30)).seqNr(395L)));

        // When
        final List<InhaberJn> result = stepUnderTest.fetchLegacyEntities(List.of(compositeKey1, compositeKey2));

        // Then
        assertThat(result)
                .hasSize(2)
                .map(InhaberJn::getSeqNr)
                .contains(135L, 260L);
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedRegistrationChangeLogs() {
        // Given
        final var datetime = LocalDateTime.of(2025, 6, 5, 14, 53);
        final var compositeKey1 = new InhaberJnCompositeKey("test1", datetime.withSecond(10), 135L);
        final var compositeKey2 = new InhaberJnCompositeKey("test2", datetime.withSecond(20), 260L);
        final var compositeKey3 = new InhaberJnCompositeKey("test3", datetime.withSecond(30), 420L);
        final var registrationChangeLog1 = storageHelper.store(RegistrationChangeLogGenerator.generate(
                rgl -> rgl.legacyInhaberJnCompositeKey(compositeKey1.asString())));
        final var registrationChangeLog2 = storageHelper.store(RegistrationChangeLogGenerator.generate(
                rgl -> rgl.legacyInhaberJnCompositeKey(compositeKey2.asString())));
        storageHelper.store(RegistrationChangeLogGenerator.generate(
                rgl -> rgl.legacyInhaberJnCompositeKey(compositeKey1.asString())));
        storageHelper.store(RegistrationChangeLogGenerator.generate(
                rgl -> rgl.legacyInhaberJnCompositeKey("someKey")));

        // When
        final var result = stepUnderTest.fetchPreziusEntitiesMap(List.of(compositeKey1, compositeKey2, compositeKey3));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(compositeKey1).getId()).isEqualTo(registrationChangeLog1.getId());
        assertThat(result.get(compositeKey2).getId()).isEqualTo(registrationChangeLog2.getId());
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewRegistrationChangeLog() {
        //testCreateNewPreziusEntity(200L, 1, null, null, true);

        // Given
        final long inhSeqNr = 100L;
        final long zeiSeqNr = 200L;
        final int zeiTyp = 1;
        final long bewSeqNr = 220L;
        final int bewTyp = 3;
        final String notes = "UPDATE ALT ADRESSE";
        final LocalDateTime dateTime = LocalDateTime.of(2024, 3, 4, 12, 15);
        final var legacyOwner = storageHelper.store(LegacyOwnerGenerator.generate(lo -> lo.legacySequenceNumber(inhSeqNr)));
        storageHelper.store(zeichenGenerator.generate(zeichen -> zeichen.seqNr(zeiSeqNr).typ(zeiTyp)));
        storageHelper.store(RegistrationGenerator.generateAsMark(
                mr -> mr.shabSequenceNumber(zeiSeqNr).markType(MarkType.RESPONSIBILITY_MARK).legacyOwner(legacyOwner)));
        storageHelper.store(bewilligungGenerator.generate(bewilligung -> bewilligung.seqNr(bewSeqNr).typ(bewTyp)));
        storageHelper.store(RegistrationGenerator.generateAsLicence(
                lr -> lr.shabSequenceNumber(bewSeqNr).licenceType(LicenceType.MELTERS_LICENCE).legacyOwner(legacyOwner)));
        final var inhaberJn = inhaberJnGenerator.generate(
                inh -> inh
                        .jnNotes(notes)
                        .jnDateTime(dateTime)
                        .seqNr(inhSeqNr));

        // When
        stepUnderTest.createNewPreziusEntity(inhaberJn);

        // Then
        final var registrationChangeLogs = registrationChangeLogJpaRepository.getByLegacyInhaberJnCompositeKeyIn(List.of(new InhaberJnCompositeKey(notes, dateTime, inhSeqNr).asString()));
        assertThat(registrationChangeLogs).hasSize(2);
        assertThat(registrationChangeLogs).extracting(RegistrationChangeLog::getChangeType).containsOnly(RegistrationChangeType.BUSINESS_PARTNER_CHANGE);
    }
}
