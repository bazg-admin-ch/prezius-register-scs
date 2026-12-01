package ch.admin.bazg.prezius.register.domain.persisted.markattributes;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MarkDescriptorTest {

    @Test
    void createFromLegacyData_whenCalled_thenAllFieldsAreSet() {
        // Given
        final long legacySequenceNumber = 45L;
        final String descriptionDe = "Beschreibung";
        final String descriptionFr = "Description";
        final String descriptionIt = "Descrizione";
        final String descriptionEn = "Description";
        final String remark = "Test remark";
        final LocalDate createdOn = LocalDate.of(2025, 3, 9);
        final LocalDate modifiedOn = LocalDate.of(2025, 4, 21);

        // When
        final MarkDescriptor result = MarkDescriptor.createFromLegacyData(
                legacySequenceNumber,
                descriptionDe, descriptionFr, 
                descriptionIt, descriptionEn, 
                remark,
                createdOn, modifiedOn);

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
        assertThat(result.getCreatedAt()).isEqualTo(LocalDateTime.of(2025, 3, 9, 0, 0, 0, 0));
        assertThat(result.getModifiedAt()).isEqualTo(LocalDateTime.of(2025, 4, 21, 0, 0, 0, 0));
        assertThat(result.getMarkDescriptorToMarkRegistrationSet()).isEmpty();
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
        final MarkDescriptor result = MarkDescriptor.createNew(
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
        assertThat(result.getMarkDescriptorToMarkRegistrationSet()).isEmpty();
    }

    @Test
    void synchronizeWithLegacyData_whenCalled_thenMarkDescriptorIsUpdated() {
        final long legacySequenceNumber = 34L;
        final LocalDateTime originalCreatedAt = LocalDateTime.now().minusYears(1);
        final var markDescriptor = MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(legacySequenceNumber).createdAt(originalCreatedAt));
        final String descriptionDe = "Beschreibung";
        final String descriptionFr = "Description";
        final String descriptionIt = "Descrizione";
        final String descriptionEn = "Description";
        final String remark = "Test remark";
        final LocalDate modifiedOn = LocalDate.of(2025, 3, 15);

        markDescriptor.synchronizeWithLegacyData(descriptionDe, descriptionFr, descriptionIt, descriptionEn, remark, modifiedOn);

        assertThat(markDescriptor.getLegacySequenceNumber()).isEqualTo(legacySequenceNumber);
        assertThat(markDescriptor.getTranslatedDescription()).isNotNull();
        assertThat(markDescriptor.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(markDescriptor.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(markDescriptor.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(markDescriptor.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(markDescriptor.getRemark()).isEqualTo(remark);
        assertThat(markDescriptor.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(markDescriptor.getModifiedAt()).isEqualTo(LocalDateTime.of(2025, 3, 15, 0, 0, 0, 0));
        assertThat(markDescriptor.getMarkDescriptorToMarkRegistrationSet()).isEmpty();
    }
}
