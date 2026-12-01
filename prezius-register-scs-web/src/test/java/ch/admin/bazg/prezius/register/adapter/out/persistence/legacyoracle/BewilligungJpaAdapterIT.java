package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.BewilligungJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Bewilligung;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.BewilligungGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class BewilligungJpaAdapterIT extends ITBase {

    private final BewilligungGenerator bewilligungGenerator = new BewilligungGenerator();

    private final BewilligungJpaAdapter adapterUnderTest;
    private final BewilligungJpaRepository bewilligungJpaRepository;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        saveEntities();

        final var entities = adapterUnderTest.findAllById(List.of(new BewilligungCompositeKey(1L, 2), new BewilligungCompositeKey(3L, 2)));
        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(Bewilligung::getSeqNr).containsExactly(1L, 3L);
    }

    @Test
    void findAllIdsAfterUpdateDate_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        final var updatedAt = LocalDate.of(2025, 5, 8);
        final var bewilligung1 = storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(1L).typ(3).dm(LocalDate.of(2025, 5, 8))));
        final var bewilligung2 = storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(2L).typ(2).dm(LocalDate.of(2025, 5, 9))));
        final var bewilligungBeforeUpdateData = storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(3L).typ(2).dm(LocalDate.of(2025, 5, 7))));
        final var bewilligungWrongType = storageHelper.store(bewilligungGenerator.generate(b -> b.seqNr(4L).typ(1).dm(LocalDate.of(2025, 5, 9))));

        final var ids = adapterUnderTest.findAllIdsAfterUpdateDateAndTypIn(updatedAt, List.of(2, 3));

        assertThat(ids)
                .hasSize(2)
                .extracting(BewilligungCompositeKey::seqNr)
                .containsExactly(bewilligung1.getSeqNr(), bewilligung2.getSeqNr())
                .doesNotContain(bewilligungBeforeUpdateData.getSeqNr(), bewilligungWrongType.getSeqNr());
    }

    private void saveEntities() {
        bewilligungJpaRepository.saveAll(List.of(
                bewilligungGenerator.generate(b -> b.seqNr(1L).dm(LocalDate.of(2025, 5, 1))),
                bewilligungGenerator.generate(b -> b.seqNr(2L).dm(LocalDate.of(2025, 5, 8))),
                bewilligungGenerator.generate(b -> b.seqNr(3L).dm(LocalDate.of(2025, 5, 20)))));
    }
}