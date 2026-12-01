package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenGenerator;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmen;
import ch.admin.bazg.prezius.register.domain.legacy.ZuRahmenCompositeKey;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ZuRahmenJpaAdapterIT extends ITBase {

    private final ZuRahmenGenerator zuRahmenGenerator = new ZuRahmenGenerator();

    private final ZuRahmenJpaAdapter adapterUnderTest;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        final var connection1 =  storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(10L).zeiSeqNr(100L).zeiTyp(1)));
        storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(20L).zeiSeqNr(200L).zeiTyp(2)));
        final var connection3 = storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(30L).zeiSeqNr(300L).zeiTyp(3)));

        final var entities = adapterUnderTest.findAllById(List.of(new ZuRahmenCompositeKey(10L, 100L, 1), new ZuRahmenCompositeKey(30L, 300L, 3)));
        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(ZuRahmen::getZeiSeqNr).containsExactly(connection1.getZeiSeqNr(), connection3.getZeiSeqNr());
    }

    @Test
    void findAllIdsCreatedAfter_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        final var createdAt = LocalDate.of(2025, 5, 8);
        storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(10L).zeiSeqNr(100L).zeiTyp(1).dc(LocalDate.of(2025, 5, 7))));
        final var connection2 =  storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(20L).zeiSeqNr(200L).zeiTyp(2).dc(LocalDate.of(2025, 5, 8))));
        final var connection3 = storageHelper.store(zuRahmenGenerator.generate(b -> b.ramSeqNr(30L).zeiSeqNr(300L).zeiTyp(3).dc(LocalDate.of(2025, 5, 9))));

        final var ids = adapterUnderTest.findAllIdsCreatedAfter(createdAt);

        assertThat(ids).hasSize(2);
        assertThat(ids).extracting(ZuRahmenCompositeKey::zeiSeqNr).containsExactly(connection2.getZeiSeqNr(), connection3.getZeiSeqNr());
    }
}