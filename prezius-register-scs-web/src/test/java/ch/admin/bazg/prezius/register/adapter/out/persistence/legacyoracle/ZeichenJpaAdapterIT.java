package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZeichenJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.Zeichen;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenCompositeKey;
import ch.admin.bazg.prezius.register.domain.legacy.ZeichenGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ZeichenJpaAdapterIT extends ITBase {

    private final ZeichenGenerator zeichenGenerator = new ZeichenGenerator();

    private final ZeichenJpaAdapter adapterUnderTest;
    private final ZeichenJpaRepository zeichenJpaRepository;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        final var zeichen1 = zeichenJpaRepository.save(zeichenGenerator.generate(b -> b.seqNr(1L).typ(1)));
        final var zeichen2 = zeichenJpaRepository.save(zeichenGenerator.generate(b -> b.seqNr(2L).typ(1)));
        zeichenJpaRepository.save(zeichenGenerator.generate(b -> b.seqNr(2L).typ(2)));

        final var entities = adapterUnderTest.findAllById(List.of(zeichen1.getId(), zeichen2.getId()));

        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(Zeichen::getSeqNr).containsExactly(zeichen1.getSeqNr(), zeichen2.getSeqNr());
    }

    @Test
    void findAllIdsAfterUpdateDate_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        saveEntities();

        final var ids = adapterUnderTest.findAllIdsAfterUpdateDate(LocalDate.of(2025, 5, 8));
        assertThat(ids).hasSize(2);
        assertThat(ids).extracting(ZeichenCompositeKey::seqNr).containsExactly(2L, 3L);
    }

    @Test
    void findById_whenCalledWithIds_thenReturn() {
        //Given
        final var zeichen1 = zeichenJpaRepository.save(zeichenGenerator.generate(b -> b.seqNr(1L).typ(1)));
        zeichenJpaRepository.save(zeichenGenerator.generate(b -> b.seqNr(1L).typ(2)));

        //When
        final var result = adapterUnderTest.findById(zeichen1.getId());

        //Then
        assertThat(result)
                .isPresent()
                .map(Zeichen::getId)
                .contains(zeichen1.getId());
    }

    @Test
    void findById_whenCalledWithIds_thenReturnEmpty() {
        final var result = zeichenJpaRepository.findById(new ZeichenCompositeKey(1L, 5));

        assertThat(result).isEmpty();
    }

    private void saveEntities() {
        zeichenJpaRepository.saveAll(List.of(
                zeichenGenerator.generate(b -> b.seqNr(1L).typ(2).dm(LocalDate.of(2025, 5, 1))),
                zeichenGenerator.generate(b -> b.seqNr(2L).typ(2).dm(LocalDate.of(2025, 5, 8))),
                zeichenGenerator.generate(b -> b.seqNr(3L).typ(2).dm(LocalDate.of(2025, 5, 20)))));
    }
}