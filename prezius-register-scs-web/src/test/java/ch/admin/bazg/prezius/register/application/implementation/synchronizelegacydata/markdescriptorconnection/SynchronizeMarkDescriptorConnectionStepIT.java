package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptorconnection;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.SynchronizationInconsistencyException;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistrationId;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeMarkDescriptorConnectionStepIT extends ITBase {

    @Autowired
    private SynchronizeMarkDescriptorConnectionStep stepUnderTest;

    @Test
    void fetchLegacyEntities_shouldReturnZuMerkmalList() {
        // Given
        final var zuMerkmalId1 = new ZuMerkmalCompositeKey(1L, 4L, 2);
        final var zuMerkmalId2 = new ZuMerkmalCompositeKey(21L, 45L, 3);
        storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(zuMerkmalId1.mrkSeqNr()).zeiSeqNr(zuMerkmalId1.zeiSeqNr()).zeiTyp(zuMerkmalId1.zeiTyp())));
        storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(zuMerkmalId2.mrkSeqNr()).zeiSeqNr(zuMerkmalId2.zeiSeqNr()).zeiTyp(zuMerkmalId2.zeiTyp())));

        // When
        final List<ZuMerkmal> result = stepUnderTest.fetchLegacyEntities(List.of(zuMerkmalId1, zuMerkmalId2));

        // Then
        assertThat(result)
                .hasSize(2)
                .map(ZuMerkmal::getId)
                .contains(zuMerkmalId1, zuMerkmalId2);
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedMarkDescriptorToMarkRegistrations() {
        // Given
        final var zuMerkmalId1 = new ZuMerkmalCompositeKey(1L, 4L, 1);
        final var zuMerkmalId2 = new ZuMerkmalCompositeKey(21L, 45L, 1);
        final var zuMerkmalIdNoConnection = new ZuMerkmalCompositeKey(466L, 4L, 1);
        final var existingMarkDescriptor1 = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(zuMerkmalId1.mrkSeqNr())));
        final var existingMarkRegistration1 = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.shabSequenceNumber(zuMerkmalId1.zeiSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var existingMarkDescriptor2 = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(zuMerkmalId2.mrkSeqNr())));
        final var existingMarkRegistration2 = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.shabSequenceNumber(zuMerkmalId2.zeiSeqNr()).markType(MarkType.RESPONSIBILITY_MARK)));
        final var connection1 = storageHelper.store(MarkDescriptorToMarkRegistration.createNew(existingMarkDescriptor1, existingMarkRegistration1));
        final var connection2 = storageHelper.store(MarkDescriptorToMarkRegistration.createNew(existingMarkDescriptor2, existingMarkRegistration2));

        // When
        final Map<ZuMerkmalCompositeKey, MarkDescriptorToMarkRegistration> result = stepUnderTest.fetchPreziusEntitiesMap(List.of(zuMerkmalId1, zuMerkmalId2, zuMerkmalIdNoConnection));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(zuMerkmalId1).getId()).isEqualTo(connection1.getId());
        assertThat(result.get(zuMerkmalId2).getId()).isEqualTo(connection2.getId());
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewMarkDescriptorToMarkRegistrations() {
        final long merkmalSequenceNumber = 67L;
        final long zeichenSequenceNumber = 3L;
        final int zeichenTyp = 1;
        final LocalDate createdOn = LocalDate.of(2024, 3, 4);
        final var zuMerkmal = zuMerkmalGenerator.generate(
                b -> b
                        .zeiSeqNr(zeichenSequenceNumber)
                        .mrkSeqNr(merkmalSequenceNumber)
                        .zeiTyp(zeichenTyp)
                        .dc(createdOn));
        storageHelper.store(zeichenGenerator.generate(b -> b.seqNr(zeichenSequenceNumber).typ(zeichenTyp).kM(0)));
        final var existingMarkDescriptor = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(merkmalSequenceNumber)));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .shabSequenceNumber(zeichenSequenceNumber)
                .markType(MarkType.RESPONSIBILITY_MARK)));

        // When
        stepUnderTest.createNewPreziusEntity(zuMerkmal);

        // Then
        final var connectionId = new MarkDescriptorToMarkRegistrationId(existingMarkDescriptor.getId(), existingMarkRegistration.getId());
        final var foundConnection = markDescriptorToMarkRegistrationJpaRepository.findById(connectionId).orElseThrow();
        assertThat(foundConnection.getMarkDescriptor().getId()).isEqualTo(existingMarkDescriptor.getId());
        assertThat(foundConnection.getMarkRegistration().getId()).isEqualTo(existingMarkRegistration.getId());
        assertThat(foundConnection.getCreatedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(createdOn.atStartOfDay().truncatedTo(ChronoUnit.MILLIS));
        assertThat(foundConnection.getModifiedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(createdOn.atStartOfDay().truncatedTo(ChronoUnit.MILLIS));
    }

    @Test
    void createNewPreziusEntity_whenZeichenNotFound_thenThrowSynchronizationInconsistencyException() {
        final long merkmalSequenceNumber = 67L;
        final long zeichenSequenceNumber = 3L;
        final int zeichenTyp = 1;
        final var zuMerkmal = zuMerkmalGenerator.generate(
                b -> b
                        .zeiSeqNr(zeichenSequenceNumber)
                        .mrkSeqNr(merkmalSequenceNumber)
                        .zeiTyp(zeichenTyp));
        storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(merkmalSequenceNumber)));
        storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .shabSequenceNumber(zeichenSequenceNumber)
                .markType(MarkType.RESPONSIBILITY_MARK)));

        // When / Then
        assertThrows(SynchronizationInconsistencyException.class, () -> stepUnderTest.createNewPreziusEntity(zuMerkmal));
    }

    @Test
    void createNewPreziusEntity_whenMarkDescriptorNotFound_thenThrowSynchronizationInconsistencyException() {
        final long merkmalSequenceNumber = 67L;
        final long zeichenSequenceNumber = 3L;
        final int zeichenTyp = 1;
        final var zuMerkmal = zuMerkmalGenerator.generate(
                b -> b
                        .zeiSeqNr(zeichenSequenceNumber)
                        .mrkSeqNr(merkmalSequenceNumber)
                        .zeiTyp(zeichenTyp));
        storageHelper.store(zeichenGenerator.generate(b -> b.seqNr(zeichenSequenceNumber).typ(zeichenTyp).kM(0)));
        storageHelper.store(RegistrationGenerator.generateAsMark(b -> b
                .shabSequenceNumber(zeichenSequenceNumber)
                .markType(MarkType.RESPONSIBILITY_MARK)));

        // When / Then
        assertThrows(SynchronizationInconsistencyException.class, () -> stepUnderTest.createNewPreziusEntity(zuMerkmal));
    }

    @Test
    void createNewPreziusEntity_whenMarkRegistrationNotFound_thenThrowSynchronizationInconsistencyException() {
        final long merkmalSequenceNumber = 67L;
        final long zeichenSequenceNumber = 3L;
        final int zeichenTyp = 1;
        final var zuMerkmal = zuMerkmalGenerator.generate(
                b -> b
                        .zeiSeqNr(zeichenSequenceNumber)
                        .mrkSeqNr(merkmalSequenceNumber)
                        .zeiTyp(zeichenTyp));
        storageHelper.store(zeichenGenerator.generate(b -> b.seqNr(zeichenSequenceNumber).typ(zeichenTyp).kM(0)));
        storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(merkmalSequenceNumber)));

        // When / Then
        assertThrows(SynchronizationInconsistencyException.class, () -> stepUnderTest.createNewPreziusEntity(zuMerkmal));
    }

    @Test
    void updatePreziusEntity_shouldUpdateExistingMarkDescriptorToMarkRegistrations() {
        final long merkmalSequenceNumber = 4786L;
        final long zeichenSequenceNumber = 34L;
        final LocalDate createdOn = LocalDate.of(2025, 3, 4);
        final var zuMerkmal = zuMerkmalGenerator.generate(
                b -> b
                        .zeiSeqNr(zeichenSequenceNumber)
                        .mrkSeqNr(merkmalSequenceNumber)
                        .zeiTyp(1)
                        .dc(createdOn));
        final var existingMarkDescriptor = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(merkmalSequenceNumber)));
        final var existingMarkRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(b -> b.shabSequenceNumber(zeichenSequenceNumber).markType(MarkType.RESPONSIBILITY_MARK)));
        final var existingConnection = storageHelper.store(
                MarkDescriptorToMarkRegistration.createFromLegacyData(existingMarkDescriptor, existingMarkRegistration, LocalDate.of(2024, 3, 4)));

        // When
        stepUnderTest.updatePreziusEntity(zuMerkmal, existingConnection);

        // Then
        final var connectionId = new MarkDescriptorToMarkRegistrationId(existingMarkDescriptor.getId(), existingMarkRegistration.getId());
        final var foundConnection = markDescriptorToMarkRegistrationJpaRepository.findById(connectionId).orElseThrow();
        assertThat(foundConnection.getMarkDescriptor().getId()).isEqualTo(existingMarkDescriptor.getId());
        assertThat(foundConnection.getMarkRegistration().getId()).isEqualTo(existingMarkRegistration.getId());
        assertThat(foundConnection.getCreatedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(createdOn.atStartOfDay().truncatedTo(ChronoUnit.MILLIS));
        assertThat(foundConnection.getModifiedAt()).isEqualTo(createdOn.atStartOfDay());
    }

}