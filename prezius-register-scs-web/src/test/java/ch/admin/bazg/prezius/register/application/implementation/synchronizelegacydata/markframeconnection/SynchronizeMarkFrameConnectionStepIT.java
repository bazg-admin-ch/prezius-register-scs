package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframeconnection;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeMarkFrameConnectionStepIT extends ITBase {

    private final SynchronizeMarkFrameConnectionStep stepUnderTest;
    
    @Test
    void fetchLegacyEntities_shouldReturnZuRahmenList() {
        // Given
        final var zuRahmen1 = storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(10L).zeiSeqNr(100L).zeiTyp(1)));
        final var zuRahmen2 = storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(20L).zeiSeqNr(200L).zeiTyp(2)));
        final var ids = List.of(
                new ZuRahmenCompositeKey(zuRahmen1.getRamSeqNr(), zuRahmen1.getZeiSeqNr(), zuRahmen1.getZeiTyp()),
                new ZuRahmenCompositeKey(zuRahmen2.getRamSeqNr(), zuRahmen2.getZeiSeqNr(), zuRahmen2.getZeiTyp())
        );
        
        // When
        final List<ZuRahmen> result = stepUnderTest.fetchLegacyEntities(ids);
        
        // Then
        assertThat(result)
                .hasSize(2)
                .extracting(ZuRahmen::getRamSeqNr)
                .contains(zuRahmen1.getRamSeqNr(), zuRahmen2.getRamSeqNr());
    }
    
    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedConnections() {
        // Given
        final var zuRahmenId1 = new ZuRahmenCompositeKey(1L, 4L, 1);
        final var zuRahmenId2 = new ZuRahmenCompositeKey(21L, 45L, 2);
        final var zuRahmenId1NoConnection = new ZuRahmenCompositeKey(466L, 4L, 1);

        final var existingMarkRegistration1 = storageHelper.store(RegistrationGenerator.generateAsMark(
                r -> r.markType(MarkType.RESPONSIBILITY_MARK).shabSequenceNumber(zuRahmenId1.zeiSeqNr())));
        final var existingMarkRegistration2 = storageHelper.store(RegistrationGenerator.generateAsMark(
                r -> r.markType(MarkType.INDIVIDUAL_MELTERS_MARK).shabSequenceNumber(zuRahmenId2.zeiSeqNr())));
        final var existingMarkFrame1 = storageHelper.store(MarkFrameGenerator.generate(f -> f.legacySequenceNumber(zuRahmenId1.ramSeqNr())));
        final var existingMarkFrame2 = storageHelper.store(MarkFrameGenerator.generate(f -> f.legacySequenceNumber(zuRahmenId2.ramSeqNr())));
        final var connection1 = storageHelper.store(
                MarkFrameToMarkRegistration.createNew(existingMarkFrame1, existingMarkRegistration1));
        final var connection2 = storageHelper.store(
                MarkFrameToMarkRegistration.createNew(existingMarkFrame2, existingMarkRegistration2));
        
        // When
        final Map<ZuRahmenCompositeKey, MarkFrameToMarkRegistration> result = stepUnderTest.fetchPreziusEntitiesMap(List.of(zuRahmenId1, zuRahmenId2, zuRahmenId1NoConnection));
        
        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(zuRahmenId1).getId()).isEqualTo(connection1.getId());
        assertThat(result.get(zuRahmenId2).getId()).isEqualTo(connection2.getId());
    }
    
    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewConnection() {
        // Given
        final var zeichen = storageHelper.store(zeichenGenerator.generate(z -> z.seqNr(100L).typ(1)));
        final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                r -> r.markType(MarkType.RESPONSIBILITY_MARK).shabSequenceNumber(zeichen.getSeqNr())));
        final var markFrame = storageHelper.store(MarkFrameGenerator.generate(f -> f.legacySequenceNumber(10L)));
        final var createdOn  = LocalDate.of(2024, 5, 10);
        
        final var zuRahmen = storageHelper.store(zuRahmenGenerator.generate(z -> z
                .ramSeqNr(markFrame.getLegacySequenceNumber())
                .zeiSeqNr(markRegistration.getShabSequenceNumber())
                .zeiTyp(1)
                .dc(createdOn)));
        
        // When
        stepUnderTest.createNewPreziusEntity(zuRahmen);
        
        // Then
        final var connections = markFrameToMarkRegistrationJpaRepository.findAll();
        assertThat(connections).hasSize(1);
        
        final var connection = connections.getFirst();
        assertThat(connection.getMarkFrame().getId()).isEqualTo(markFrame.getId());
        assertThat(connection.getMarkRegistration().getId()).isEqualTo(markRegistration.getId());
        assertThat(connection.getCreatedAt()).isEqualTo(createdOn.atStartOfDay());
        assertThat(connection.getModifiedAt()).isEqualTo(createdOn.atStartOfDay());
    }
    
    @Test
    void updatePreziusEntity_shouldUpdateExistingConnection() {
        // Given
        final var zeichen = storageHelper.store(zeichenGenerator.generate(z -> z.seqNr(100L).typ(1)));
        final var markRegistration = storageHelper.store(RegistrationGenerator.generateAsMark(
                r -> r.markType(MarkType.RESPONSIBILITY_MARK).shabSequenceNumber(zeichen.getSeqNr())));
        final var markFrame = storageHelper.store(MarkFrameGenerator.generate(f -> f.legacySequenceNumber(10L)));
        
        final var existingConnection = storageHelper.store(
                MarkFrameToMarkRegistration.createFromLegacyData(
                        markFrame, markRegistration, 
                        LocalDate.of(2024, 1, 1)));
        
        final LocalDate updatedCreatedDate = LocalDate.of(2024, 7, 20);
        final var zuRahmen = storageHelper.store(zuRahmenGenerator.generate(z -> z
                .ramSeqNr(markFrame.getLegacySequenceNumber())
                .zeiSeqNr(markRegistration.getShabSequenceNumber())
                .zeiTyp(1)
                .dc(updatedCreatedDate)));
        
        // When
        stepUnderTest.updatePreziusEntity(zuRahmen, existingConnection);
        
        // Then
        final var updatedConnection = markFrameToMarkRegistrationJpaRepository.findById(existingConnection.getId()).orElseThrow();
        assertThat(updatedConnection.getModifiedAt()).isEqualTo(updatedCreatedDate.atStartOfDay());
        assertThat(updatedConnection.getCreatedAt()).isEqualTo(updatedCreatedDate.atStartOfDay());
        assertThat(updatedConnection.getMarkFrame().getId()).isEqualTo(markFrame.getId());
        assertThat(updatedConnection.getMarkRegistration().getId()).isEqualTo(markRegistration.getId());
    }
}
