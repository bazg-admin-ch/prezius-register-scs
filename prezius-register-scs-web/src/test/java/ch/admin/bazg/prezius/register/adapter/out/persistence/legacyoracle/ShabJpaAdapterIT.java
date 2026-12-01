package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.entities.ShabGenerator;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ShabJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Shab;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ShabJpaAdapterIT extends ITBase {

    private final ShabGenerator ShabGenerator = new ShabGenerator();

    private final ShabJpaAdapter adapterUnderTest;
    private final ShabJpaRepository shabJpaRepository;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        saveEntities();

        final var entities = adapterUnderTest.findAllById(List.of(20L, 30L));
        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(Shab::getSeqNr).containsExactly(20L, 30L);
    }

    @Test
    void findAllIdsAfterUpdateDate_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        saveEntities();

        final var ids = adapterUnderTest.findAllIdsAfterUpdateDate(LocalDate.of(2025, 5, 12));
        assertThat(ids)
                .hasSize(2)
                .containsExactly(30L, 50L);
    }

    private void saveEntities() {
        shabJpaRepository.saveAll(List.of(
                ShabGenerator.generate(b -> b.seqNr(10L).publArt("1").dm(LocalDate.of(2025, 5, 1))),
                ShabGenerator.generate(b -> b.seqNr(20L).publArt("2").dm(LocalDate.of(2025, 5, 8))),
                ShabGenerator.generate(b -> b.seqNr(30L).publArt("3").dm(LocalDate.of(2025, 5, 12))),
                ShabGenerator.generate(b -> b.seqNr(40L).publArt("4").dm(LocalDate.of(2025, 5, 18))),
                ShabGenerator.generate(b -> b.seqNr(50L).publArt("5").dm(LocalDate.of(2025, 5, 22)))));
    }
}