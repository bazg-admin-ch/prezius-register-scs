package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markframe;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeMarkFrameStepIT extends ITBase {

    @Autowired
    private SynchronizeMarkFrameStep stepUnderTest;

    @Test
    void fetchLegacyEntities_shouldReturnRahmenList() {
        // Given
        final var seqNr1 = 6L;
        final var seqNr2 = 9L;
        storageHelper.store(rahmenGenerator.generate(b -> b.seqNr(seqNr1)));
        storageHelper.store(rahmenGenerator.generate(b -> b.seqNr(seqNr2)));

        // When
        final List<Rahmen> result = stepUnderTest.fetchLegacyEntities(List.of(seqNr1, seqNr2));

        // Then
        assertThat(result)
                .hasSize(2)
                .map(Rahmen::getSeqNr)
                .contains(seqNr1, seqNr2);
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedMarkFrames() {
        // Given
        final long sequenceNumber1 = 37L;
        final long sequenceNumber2 = 842L;
        final long sequenceNumberNoLegacyOwner = 1583L;
        final var markFrame1 = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber1)));
        final var markFrame2 = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber2)));

        // When
        final Map<Long, MarkFrame> result = stepUnderTest.fetchPreziusEntitiesMap(List.of(sequenceNumber1, sequenceNumber2, sequenceNumberNoLegacyOwner));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(sequenceNumber1).getId()).isEqualTo(markFrame1.getId());
        assertThat(result.get(sequenceNumber2).getId()).isEqualTo(markFrame2.getId());
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewMarkFrame() {
        // Given
        final long sequenceNumber = 4786L;
        final String descriptionDe = "German description";
        final String descriptionFr = "French description";
        final String descriptionIt = "Italian description";
        final String descriptionEn = "English description";
        final String remark = "Test Remark";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var rahmen = rahmenGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .beschreibD(descriptionDe)
                        .beschreibF(descriptionFr)
                        .beschreibI(descriptionIt)
                        .beschreibE(descriptionEn)
                        .bemerkung(remark)
                        .dc(createdAt)
                        .dm(modifiedAt));

        // When
        stepUnderTest.createNewPreziusEntity(rahmen);

        // Then
        final var foundMarkFrame = markFrameJpaRepository.getByLegacySequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkFrame.getLegacySequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(foundMarkFrame.getRemark()).isEqualTo(remark);
        assertThat(foundMarkFrame.getCreatedAt()).isEqualTo(LocalDateTime.of(createdAt, LocalTime.of(0, 0, 0)));
        assertThat(foundMarkFrame.getModifiedAt()).isEqualTo(LocalDateTime.of(modifiedAt, LocalTime.of(0, 0, 0)));
    }

    @Test
    void updatePreziusEntity_shouldUpdateExistingMarkFrame() {
        // Whole seconds so the value round-trips exactly through the database precision
        final var fixedNow = LocalDateTime.of(2024, 3, 4, 10, 0, 0);
        final long sequenceNumber = 4786L;
        final String descriptionDe = "Updated German description";
        final String descriptionFr = "Updated French description";
        final String descriptionIt = "Updated Italian description";
        final String descriptionEn = "Updated English description";
        final String remark = "Updated Test Remark";
        final LocalDate modifiedAt = LocalDate.of(2025, 5, 30);

        try (final MockedStatic<LocalDateTime> mockedLocalDateTime = Mockito.mockStatic(LocalDateTime.class, Mockito.CALLS_REAL_METHODS)) {
            mockedLocalDateTime.when(LocalDateTime::now).thenReturn(fixedNow);
            final var rahmen = rahmenGenerator.generate(
                    inh -> inh
                            .seqNr(sequenceNumber)
                            .beschreibD(descriptionDe)
                            .beschreibF(descriptionFr)
                            .beschreibI(descriptionIt)
                            .beschreibE(descriptionEn)
                            .bemerkung(remark)
                            .dm(modifiedAt));
            final var existingMarkFrame = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber)));

            // When
            stepUnderTest.updatePreziusEntity(rahmen, existingMarkFrame);

            // Then
            final var foundMarkFrame = markFrameJpaRepository.findById(existingMarkFrame.getId()).orElseThrow();
            assertThat(foundMarkFrame.getLegacySequenceNumber()).isEqualTo(sequenceNumber);
            assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
            assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
            assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
            assertThat(foundMarkFrame.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
            assertThat(foundMarkFrame.getRemark()).isEqualTo(remark);
            assertThat(foundMarkFrame.getCreatedAt()).isEqualTo(fixedNow);
            assertThat(foundMarkFrame.getModifiedAt()).isEqualTo(LocalDateTime.of(modifiedAt, LocalTime.of(0, 0, 0)));
        }
    }

}
