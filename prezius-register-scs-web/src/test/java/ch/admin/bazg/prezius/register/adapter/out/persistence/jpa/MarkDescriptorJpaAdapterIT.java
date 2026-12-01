package ch.admin.bazg.prezius.register.adapter.out.persistence.jpa;

import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptor;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorGenerator;
import ch.admin.bazg.prezius.register.domain.persisted.markattributes.MarkDescriptorToMarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.MarkRegistration;
import ch.admin.bazg.prezius.register.domain.persisted.registration.RegistrationGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class MarkDescriptorJpaAdapterIT extends ITBase {

    private final MarkDescriptorJpaAdapter adapterUnderTest;
    private final MarkDescriptorJpaRepository markDescriptorJpaRepository;
    private final RegistrationJpaRepository registrationJpaRepository;
    private final MarkDescriptorToMarkRegistrationJpaRepository markDescriptorToMarkRegistrationJpaRepository;

    @Test
    void storeMarkDescriptor_whenCalledWithNewMarkDescriptor_thenPersistsMarkDescriptor() {
        // Given
        final MarkDescriptor markDescriptor = MarkDescriptorGenerator.generate();

        // When
        final MarkDescriptor stored = adapterUnderTest.store(markDescriptor);

        // Then
        assertThat(stored).isNotNull();
        assertThat(stored.getId()).isNotNull();
        
        final MarkDescriptor found = markDescriptorJpaRepository.findById(stored.getId()).orElseThrow();
        assertThat(found.getTranslatedDescription().getDescriptionDe()).isEqualTo(markDescriptor.getTranslatedDescription().getDescriptionDe());
        assertThat(found.getTranslatedDescription().getDescriptionFr()).isEqualTo(markDescriptor.getTranslatedDescription().getDescriptionFr());
        assertThat(found.getTranslatedDescription().getDescriptionIt()).isEqualTo(markDescriptor.getTranslatedDescription().getDescriptionIt());
        assertThat(found.getTranslatedDescription().getDescriptionEn()).isEqualTo(markDescriptor.getTranslatedDescription().getDescriptionEn());
        assertThat(found.getRemark()).isEqualTo(markDescriptor.getRemark());
        assertThat(found.getLegacySequenceNumber()).isEqualTo(markDescriptor.getLegacySequenceNumber());
        assertThat(found.getCreatedAt().truncatedTo(ChronoUnit.SECONDS)).isEqualTo(markDescriptor.getCreatedAt().truncatedTo(ChronoUnit.SECONDS));
    }

    @Test
    void storeDescriptorRegistrationToMarkDescriptor_whenCalledWithValidEntities_thenCreatesRelation() {
        // Given
        final MarkDescriptor storedMarkDescriptor = markDescriptorJpaRepository.save(MarkDescriptorGenerator.generate());
        final MarkRegistration storedRegistration = registrationJpaRepository.save(RegistrationGenerator.generateAsMark());
        final MarkDescriptorToMarkRegistration relation = MarkDescriptorToMarkRegistration.createNew(storedMarkDescriptor, storedRegistration);

        // When
        final MarkDescriptorToMarkRegistration storedRelation = adapterUnderTest.store(relation);

        // Then
        assertThat(storedRelation).isNotNull();
        assertThat(storedRelation.getMarkDescriptor().getId()).isEqualTo(storedMarkDescriptor.getId());
        assertThat(storedRelation.getMarkRegistration().getId()).isEqualTo(storedRegistration.getId());
        assertThat(storedRelation.getCreatedAt()).isNotNull();
        assertThat(storedRelation.getModifiedAt()).isNotNull();

        final var allStoredRelations = markDescriptorToMarkRegistrationJpaRepository.findAll();
        assertThat(allStoredRelations).hasSize(1);
        assertThat(allStoredRelations.getFirst().getMarkDescriptor().getId()).isEqualTo(storedMarkDescriptor.getId());
        assertThat(allStoredRelations.getFirst().getMarkRegistration().getId()).isEqualTo(storedRegistration.getId());
    }

    @Test
    void getByLegacySequenceNumbers_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkDescriptors() {
        // Given
        final long sequenceNumber1 = 1001L;
        final long sequenceNumber2 = 1002L;
        final var storedMarkDescriptor1 = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber1)));
        final var storedMarkDescriptor2 = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber2)));

        // When
        final var resultList = adapterUnderTest.getByLegacySequenceNumbers(List.of(sequenceNumber1, sequenceNumber2));

        // Then
        assertThat(resultList)
                .hasSize(2)
                .map(MarkDescriptor::getId)
                .contains(storedMarkDescriptor1.getId(), storedMarkDescriptor2.getId());
    }

    @Test
    void getByLegacySequenceNumbers_whenNoMarkDescriptorWithGivenIdIsPresent_thenReturnsEmpty() {
        // Given
        storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(99L)));

        // When
        final var resultList = adapterUnderTest.getByLegacySequenceNumbers(List.of(3L));

        // Then
        assertThat(resultList).isEmpty();
    }

    @Test
    void getByLegacySequenceNumber_whenCalledWithValidLegacySequenceNumbers_thenReturnsMarkDescriptors() {
        // Given
        final long sequenceNumber = 1001L;
        final var storedMarkDescriptor = storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(sequenceNumber)));
        storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(1002L)));

        // When
        final var resultList = adapterUnderTest.getByLegacySequenceNumber(sequenceNumber);

        // Then
        assertThat(resultList)
                .isPresent()
                .map(MarkDescriptor::getId)
                .contains(storedMarkDescriptor.getId());
    }

    @Test
    void getByLegacySequenceNumber_whenNoMarkDescriptorWithGivenIdIsPresent_thenReturnEmpty() {
        // Given
        storageHelper.store(MarkDescriptorGenerator.generate(lo -> lo.legacySequenceNumber(99L)));

        // When
        final var resultList = adapterUnderTest.getByLegacySequenceNumber(3L);

        // Then
        assertThat(resultList).isEmpty();
    }

    @Test
    void getAll_whenDescriptorsExist_thenReturnThem() {
        final var markDescriptor1 = storageHelper.store(MarkDescriptorGenerator.generate());
        final var markDescriptor2 = storageHelper.store(MarkDescriptorGenerator.generate());

        final var result = adapterUnderTest.getAll();

        assertThat(result)
                .map(MarkDescriptor::getId)
                .containsExactlyInAnyOrder(markDescriptor1.getId(), markDescriptor2.getId());
    }
}
