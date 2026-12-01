package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MarkFrameTest {

    @Test
    void createFromLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final long legacySequenceNumber = 45L;
        final String descriptionDe = "Beschreibung";
        final String descriptionFr = "Description";
        final String descriptionIt = "Descrizione";
        final String descriptionEn = "Description";
        final String remark = "Test remark";
        final LocalDate createdOn = LocalDate.of(2025, 1, 31);
        final LocalDate modifiedOn = LocalDate.of(2025, 3, 15);

        // When
        final MarkFrame result = MarkFrame.createFromLegacyData(
                legacySequenceNumber,
                descriptionDe, descriptionFr, 
                descriptionIt, descriptionEn, 
                remark, createdOn, modifiedOn);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getLegacySequenceNumber()).isEqualTo(legacySequenceNumber);
        assertThat(result.getTranslatedDescription()).isNotNull();
        assertThat(result.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(result.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(result.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(result.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(result.getRemark()).isEqualTo(remark);
        assertThat(result.getCreatedAt()).isEqualTo(LocalDateTime.of(2025, 1, 31, 0, 0, 0, 0));
        assertThat(result.getModifiedAt()).isEqualTo(LocalDateTime.of(2025, 3, 15, 0, 0, 0, 0));
        assertThat(result.getMarkFrameToMarkRegistrationSet()).isEmpty();
    }

    @Test
    void createNew_whenCalled_thenAllFieldsAreSet() {
        // Given
        final String descriptionDe = "Beschreibung";
        final String descriptionFr = "Description";
        final String descriptionIt = "Descrizione";
        final String descriptionEn = "Description";
        final String remark = "Test remark";

        // When
        final MarkFrame result = MarkFrame.createNew(
                descriptionDe, descriptionFr, 
                descriptionIt, descriptionEn, 
                remark);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNull();
        assertThat(result.getLegacySequenceNumber()).isZero();
        assertThat(result.getTranslatedDescription()).isNotNull();
        assertThat(result.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(result.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(result.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(result.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(result.getRemark()).isEqualTo(remark);
        assertThat(result.getCreatedAt())
                .isBefore(LocalDateTime.now().plusMinutes(1))
                .isAfter(LocalDateTime.now().minusSeconds(1))
                .isEqualTo(result.getModifiedAt());
        assertThat(result.getMarkFrameToMarkRegistrationSet()).isEmpty();
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenLegacyOwnerIsUpdated() {
        final long legacySequenceNumber = 34L;
        final LocalDateTime originalCreatedAt = LocalDateTime.now().minusYears(1);
        final var markFrame = MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(legacySequenceNumber).createdAt(originalCreatedAt));
        final String descriptionDe = "Beschreibung";
        final String descriptionFr = "Description";
        final String descriptionIt = "Descrizione";
        final String descriptionEn = "Description";
        final String remark = "Test remark";
        final LocalDate modifiedOn = LocalDate.of(2025, 3, 15);

        markFrame.synchronizeWithLegacyData(descriptionDe, descriptionFr, descriptionIt, descriptionEn, remark, modifiedOn);

        assertThat(markFrame.getLegacySequenceNumber()).isEqualTo(legacySequenceNumber);
        assertThat(markFrame.getTranslatedDescription()).isNotNull();
        assertThat(markFrame.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(markFrame.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(markFrame.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(markFrame.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(markFrame.getRemark()).isEqualTo(remark);
        assertThat(markFrame.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(markFrame.getModifiedAt()).isEqualTo(LocalDateTime.of(2025, 3, 15, 0, 0, 0, 0));
        assertThat(markFrame.getMarkFrameToMarkRegistrationSet()).isEmpty();
    }
}
