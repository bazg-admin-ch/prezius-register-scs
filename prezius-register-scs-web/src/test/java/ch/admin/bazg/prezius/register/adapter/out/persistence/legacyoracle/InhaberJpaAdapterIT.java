package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.InhaberJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Inhaber;
import ch.admin.bazg.prezius.register.domain.legacy.InhaberGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class InhaberJpaAdapterIT extends ITBase {

    private final InhaberGenerator inhaberGenerator = new InhaberGenerator();

    private final InhaberJpaAdapter adapterUnderTest;
    private final InhaberJpaRepository inhaberJpaRepository;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        saveEntities();

        final var entities = adapterUnderTest.findAllById(List.of(2L, 3L));
        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(Inhaber::getSeqNr).containsExactly(2L, 3L);
    }

    @Test
    void findAllIdsAfterUpdateDate_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        saveEntities();

        final var ids = adapterUnderTest.findAllIdsAfterUpdateDate(LocalDate.of(2025, 5, 8));
        assertThat(ids)
                .hasSize(2)
                .containsExactly(2L, 3L);
    }

    private void saveEntities() {
        inhaberJpaRepository.saveAll(List.of(
                inhaberGenerator.generate(b -> b.seqNr(1L).dm(LocalDate.of(2025, 5, 1))),
                inhaberGenerator.generate(b -> b.seqNr(2L).dm(LocalDate.of(2025, 5, 8))),
                inhaberGenerator.generate(b -> b.seqNr(3L).dm(LocalDate.of(2025, 5, 20)))));
    }
}