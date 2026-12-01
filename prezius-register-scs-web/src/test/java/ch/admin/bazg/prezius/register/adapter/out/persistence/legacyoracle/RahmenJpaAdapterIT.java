package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.RahmenJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Rahmen;
import ch.admin.bazg.prezius.register.domain.legacy.RahmenGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RahmenJpaAdapterIT extends ITBase {

    private final RahmenGenerator RahmenGenerator = new RahmenGenerator();

    private final RahmenJpaAdapter adapterUnderTest;
    private final RahmenJpaRepository rahmenJpaRepository;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        saveEntities();

        final var entities = adapterUnderTest.findAllById(List.of(2L, 3L));
        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(Rahmen::getSeqNr).containsExactly(2L, 3L);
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
        rahmenJpaRepository.saveAll(List.of(
                RahmenGenerator.generate(b -> b.seqNr(1L).dm(LocalDate.of(2025, 5, 1))),
                RahmenGenerator.generate(b -> b.seqNr(2L).dm(LocalDate.of(2025, 5, 8))),
                RahmenGenerator.generate(b -> b.seqNr(3L).dm(LocalDate.of(2025, 5, 20)))));
    }
}