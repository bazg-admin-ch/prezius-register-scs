package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrame;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkFrameToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class MarkFrameJpaAdapterIT extends ITBase {

    private final MarkFrameJpaAdapter adapterUnderTest;
    private final MarkFrameJpaRepository markFrameJpaRepository;
    private final RegistrationJpaRepository registrationJpaRepository;
    private final MarkFrameToMarkRegistrationJpaRepository markFrameToMarkRegistrationJpaRepository;

    @Test
    void storeMarkFrame_whenCalledWithNewMarkFrame_thenPersistsMarkFrame() {
        // Given
        final MarkFrame markFrame = MarkFrameGenerator.generate();

        // When
        final MarkFrame stored = adapterUnderTest.store(markFrame);

        // Then
        assertThat(stored).isNotNull();
        assertThat(stored.getId()).isNotNull();
        
        final MarkFrame found = markFrameJpaRepository.findById(stored.getId()).orElseThrow();
        assertThat(found.getTranslatedDescription().getDescriptionDe()).isEqualTo(markFrame.getTranslatedDescription().getDescriptionDe());
        assertThat(found.getTranslatedDescription().getDescriptionFr()).isEqualTo(markFrame.getTranslatedDescription().getDescriptionFr());
        assertThat(found.getTranslatedDescription().getDescriptionIt()).isEqualTo(markFrame.getTranslatedDescription().getDescriptionIt());
        assertThat(found.getTranslatedDescription().getDescriptionEn()).isEqualTo(markFrame.getTranslatedDescription().getDescriptionEn());
        assertThat(found.getRemark()).isEqualTo(markFrame.getRemark());
        assertThat(found.getLegacySequenceNumber()).isEqualTo(markFrame.getLegacySequenceNumber());
        assertThat(found.getCreatedAt().truncatedTo(ChronoUnit.SECONDS)).isEqualTo(markFrame.getCreatedAt().truncatedTo(ChronoUnit.SECONDS));
    }

    @Test
    void storeMarkRegistrationToMarkFrame_whenCalledWithValidEntities_thenCreatesRelation() {
        // Given
        final MarkFrame storedMarkFrame = markFrameJpaRepository.save(MarkFrameGenerator.generate());
        final MarkRegistration storedRegistration = registrationJpaRepository.save(RegistrationGenerator.generateAsMark());
        final MarkFrameToMarkRegistration relation = MarkFrameToMarkRegistration.createNew(storedMarkFrame, storedRegistration);
        
        // When
        final MarkFrameToMarkRegistration storedRelation = adapterUnderTest.store(relation);
        
        // Then
        assertThat(storedRelation).isNotNull();
        assertThat(storedRelation.getMarkFrame().getId()).isEqualTo(storedMarkFrame.getId());
        assertThat(storedRelation.getMarkRegistration().getId()).isEqualTo(storedRegistration.getId());
        assertThat(storedRelation.getCreatedAt()).isNotNull();
        assertThat(storedRelation.getModifiedAt()).isNotNull();
        
        final var allStoredRelations = markFrameToMarkRegistrationJpaRepository.findAll();
        assertThat(allStoredRelations).hasSize(1);
        assertThat(allStoredRelations.getFirst().getMarkFrame().getId()).isEqualTo(storedMarkFrame.getId());
        assertThat(allStoredRelations.getFirst().getMarkRegistration().getId()).isEqualTo(storedRegistration.getId());
    }

    @Test
    void getByLegacySequenceNumbers_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkFrames() {
        final long sequenceNumber1 = 1001L;
        final long sequenceNumber2 = 1002L;
        final long sequenceNumber3 = 1003L;
        final var storedMarkFrame1 = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber1)));
        final var storedMarkFrame2 = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber2)));
        final var storedMarkFrame3 = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber3)));

        final var resultList = adapterUnderTest.getByLegacySequenceNumbers(List.of(sequenceNumber1, sequenceNumber2, sequenceNumber3));

        assertThat(resultList)
                .hasSize(3)
                .map(MarkFrame::getId)
                .contains(storedMarkFrame1.getId(), storedMarkFrame2.getId(), storedMarkFrame3.getId());
    }

    @Test
    void getByLegacySequenceNumbers_whenNoMarkFrameWithGivenIdIsPresent_thenReturnsEmpty() {
        storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(99L)));

        final var resultList = adapterUnderTest.getByLegacySequenceNumbers(List.of(3L));

        assertThat(resultList).isEmpty();
    }

    @Test
    void getByLegacySequenceNumber_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkFrames() {
        // Given
        final long sequenceNumber = 1001L;
        final var storedMarkFrame = storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber)));
        storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(1002L)));

        // When
        final var resultList = adapterUnderTest.getByLegacySequenceNumber(sequenceNumber);

        // Then
        assertThat(resultList)
                .isPresent()
                .map(MarkFrame::getId)
                .contains(storedMarkFrame.getId());
    }

    @Test
    void getByLegacySequenceNumber_whenNoMarkFrameWithGivenIdIsPresent_thenReturnEmpty() {
        // Given
        storageHelper.store(MarkFrameGenerator.generate(lo -> lo.legacySequenceNumber(99L)));

        // When
        final var resultList = adapterUnderTest.getByLegacySequenceNumber(3L);

        // Then
        assertThat(resultList).isEmpty();
    }

    @Test
    void getAll_whenFramesExist_thenReturnThem() {
        final var markFrame1 = storageHelper.store(MarkFrameGenerator.generate());
        final var markFrame2 = storageHelper.store(MarkFrameGenerator.generate());

        final var result = adapterUnderTest.getAll();

        assertThat(result)
                .map(MarkFrame::getId)
                .containsExactlyInAnyOrder(markFrame1.getId(), markFrame2.getId());
    }
}
