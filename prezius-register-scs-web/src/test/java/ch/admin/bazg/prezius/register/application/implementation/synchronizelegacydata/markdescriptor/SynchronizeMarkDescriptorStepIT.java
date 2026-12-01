package ch.admin.bazg.prezius.register.application.implementation.synchronizelegacydata.markdescriptor;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Merkmal;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class SynchronizeMarkDescriptorStepIT extends ITBase {

    @Autowired
    private SynchronizeMarkDescriptorStep stepUnderTest;

    @Test
    void fetchLegacyEntities_shouldReturnMerkmalList() {
        // Given
        final var seqNr1 = 64L;
        final var seqNr2 = 97L;
        storageHelper.store(merkmalGenerator.generate(b -> b.seqNr(seqNr1)));
        storageHelper.store(merkmalGenerator.generate(b -> b.seqNr(seqNr2)));

        // When
        final List<Merkmal> result = stepUnderTest.fetchLegacyEntities(List.of(seqNr1, seqNr2));

        // Then
        assertThat(result)
                .hasSize(2)
                .map(Merkmal::getSeqNr)
                .contains(seqNr1, seqNr2);
    }

    @Test
    void fetchPreziusEntitiesMap_shouldReturnMappedMarkDescriptors() {
        // Given
        final long sequenceNumber1 = 37L;
        final long sequenceNumber2 = 842L;
        final long sequenceNumberNoLegacyOwner = 1583L;
        final var markDescriptor1 = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber1)));
        final var markDescriptor2 = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber2)));

        // When
        final Map<Long, MarkDescriptor> result = stepUnderTest.fetchPreziusEntitiesMap(List.of(sequenceNumber1, sequenceNumber2, sequenceNumberNoLegacyOwner));

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(sequenceNumber1).getId()).isEqualTo(markDescriptor1.getId());
        assertThat(result.get(sequenceNumber2).getId()).isEqualTo(markDescriptor2.getId());
    }

    @Test
    void createNewPreziusEntity_shouldCreateAndStoreNewMarkDescriptor() {
        // Given
        final long sequenceNumber = 4786L;
        final String descriptionDe = "German description";
        final String descriptionFr = "French description";
        final String descriptionIt = "Italian description";
        final String descriptionEn = "English description";
        final String remark = "Test Remark";
        final LocalDate createdAt = LocalDate.of(2024, 3, 4);
        final LocalDate modifiedAt = LocalDate.of(2024, 4, 30);
        final var merkmal = merkmalGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .bezeichD(descriptionDe)
                        .bezeichF(descriptionFr)
                        .bezeichI(descriptionIt)
                        .bezeichE(descriptionEn)
                        .bemerkung(remark)
                        .dc(createdAt)
                        .dm(modifiedAt));

        // When
        stepUnderTest.createNewPreziusEntity(merkmal);

        // Then
        final var foundMarkDescriptor = markDescriptorJpaRepository.getByLegacySequenceNumberIn(List.of(sequenceNumber)).stream().findFirst().orElseThrow();
        assertThat(foundMarkDescriptor.getLegacySequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(foundMarkDescriptor.getRemark()).isEqualTo(remark);
        assertThat(foundMarkDescriptor.getCreatedAt()).isEqualTo(LocalDateTime.of(createdAt, LocalTime.of(0, 0, 0)));
        assertThat(foundMarkDescriptor.getModifiedAt()).isEqualTo(LocalDateTime.of(modifiedAt, LocalTime.of(0, 0, 0)));
    }

    @Test
    void updatePreziusEntity_shouldUpdateExistingMarkDescriptor() {
        final long sequenceNumber = 4786L;
        final String descriptionDe = "Updated German description";
        final String descriptionFr = "Updated French description";
        final String descriptionIt = "Updated Italian description";
        final String descriptionEn = "Updated English description";
        final String remark = "Updated Test Remark";
        final LocalDate modifiedAt = LocalDate.of(2025, 5, 30);
        final var merkmal = merkmalGenerator.generate(
                inh -> inh
                        .seqNr(sequenceNumber)
                        .bezeichD(descriptionDe)
                        .bezeichF(descriptionFr)
                        .bezeichI(descriptionIt)
                        .bezeichE(descriptionEn)
                        .bemerkung(remark)
                        .dm(modifiedAt));
        final var existingMarkDescriptor = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber)));

        // When
        stepUnderTest.updatePreziusEntity(merkmal, existingMarkDescriptor);

        // Then
        final var foundMarkDescriptor = markDescriptorJpaRepository.findById(existingMarkDescriptor.getId()).orElseThrow();
        assertThat(foundMarkDescriptor.getLegacySequenceNumber()).isEqualTo(sequenceNumber);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionDe()).isEqualTo(descriptionDe);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionFr()).isEqualTo(descriptionFr);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionIt()).isEqualTo(descriptionIt);
        assertThat(foundMarkDescriptor.getTranslatedDescription().getDescriptionEn()).isEqualTo(descriptionEn);
        assertThat(foundMarkDescriptor.getRemark()).isEqualTo(remark);
        assertThat(foundMarkDescriptor.getCreatedAt().truncatedTo(ChronoUnit.MILLIS)).isEqualTo(existingMarkDescriptor.getCreatedAt().truncatedTo(ChronoUnit.MILLIS));
        assertThat(foundMarkDescriptor.getModifiedAt()).isEqualTo(LocalDateTime.of(modifiedAt, LocalTime.of(0, 0, 0)));
    }

}