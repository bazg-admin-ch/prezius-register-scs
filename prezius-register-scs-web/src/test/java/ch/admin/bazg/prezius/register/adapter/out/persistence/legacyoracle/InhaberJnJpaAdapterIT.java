package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.InhaberJnJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJn;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberJnCompositeKey;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class InhaberJnJpaAdapterIT extends ITBase {

    private final InhaberJnJpaAdapter adapterUnderTest;
    private final InhaberJnJpaRepository inhaberJnJpaRepository;

    @Test
    void findAllById_whenCalledWithValidIds_thenReturnInhaberJns() {
        final var datetime = LocalDateTime.of(2025, 6, 5, 14, 53);
        Stream.of(5, 10, 15, 20, 25, 30, 35, 40, 45)
                .map(sequenceNumber -> inhaberJnGenerator.generate(ij ->
                        ij.seqNr(sequenceNumber.longValue()).jnNotes(sequenceNumber.toString()).jnDateTime(datetime.withSecond(sequenceNumber))))
                .forEach(ij -> storageHelper.store(ij));
        final var compositeKeys = List.of(
                new InhaberJnCompositeKey("20", datetime.withSecond(20), 20L),
                new InhaberJnCompositeKey("35", datetime.withSecond(35), 35L));

        final var resultList = adapterUnderTest.findAllById(compositeKeys);

        assertThat(resultList).hasSize(2);
        assertThat(resultList).extracting(InhaberJn::getId).containsAll(compositeKeys);
    }

    @Test
    void findAllIdsAfterUpdateDate_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        final var localDate = LocalDate.of(2025, 5, 8);
        final LocalDateTime givenDateTime = localDate.atTime(13, 10, 10);
        final var inhaberJnOneMinuteBefore = inhaberJnJpaRepository.save(inhaberJnGenerator.generate(b -> b.seqNr(1L).jnDateTime(localDate.atTime(13, 9, 11)).jnNotes("UPDATE NEU ADRESSE")));
        final var inhaberJnOneSecondBefore = inhaberJnJpaRepository.save(inhaberJnGenerator.generate(b -> b.seqNr(2L).jnDateTime(localDate.atTime(13, 10, 9)).jnNotes("UPDATE ALT ADRESSE")));
        final var inhaberJnEqual = inhaberJnJpaRepository.save(inhaberJnGenerator.generate(b -> b.seqNr(3L).jnDateTime(localDate.atTime(13, 10, 10)).jnNotes("UPDATE ALT ADRESSE")));
        final var inhaberJnOneSecondAfter = inhaberJnJpaRepository.save(inhaberJnGenerator.generate(b -> b.seqNr(4L).jnDateTime(localDate.atTime(13, 10, 11)).jnNotes("UPDATE ALT ADRESSE")));
        final var inhaberJnOneMinuteAfter = inhaberJnJpaRepository.save(inhaberJnGenerator.generate(b -> b.seqNr(5L).jnDateTime(localDate.atTime(13, 11, 9)).jnNotes("UPDATE NEU ADRESSE")));
        final var wrongJnNote = inhaberJnJpaRepository.save(inhaberJnGenerator.generate(b -> b.seqNr(6L).jnDateTime(localDate.atTime(13, 20, 10)).jnNotes("WRONG")));

        final var entities = adapterUnderTest.findAllIdsAfterUpdateDate(givenDateTime);
        assertThat(entities)
                .hasSize(3)
                .containsExactly(inhaberJnEqual.getId(), inhaberJnOneSecondAfter.getId(), inhaberJnOneMinuteAfter.getId())
                .doesNotContain(inhaberJnOneMinuteBefore.getId(), inhaberJnOneSecondBefore.getId(), wrongJnNote.getId());
    }
}