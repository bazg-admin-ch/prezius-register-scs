package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle;

import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalGenerator;
import ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.repositories.ZuMerkmalJpaRepository;
import ch.admin.bazg.prezius.register.common.ITBase;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmal;
import ch.admin.bazg.prezius.register.domain.legacy.ZuMerkmalCompositeKey;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
class ZuMerkmalJpaAdapterIT extends ITBase {

    private final ZuMerkmalGenerator zuMerkmalGenerator = new ZuMerkmalGenerator();

    private final ZuMerkmalJpaAdapter adapterUnderTest;
    private final ZuMerkmalJpaRepository zuMerkmalJpaRepository;

    @Test
    void findAllById_whenCalledWithIds_thenReturnAll() {
        final var connection1 = storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(10L).zeiSeqNr(100L).zeiTyp(1)));
        storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(20L).zeiSeqNr(200L).zeiTyp(2)));
        final var connection3 = storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(30L).zeiSeqNr(300L).zeiTyp(3)));

        final var entities = adapterUnderTest.findAllById(List.of(new ZuMerkmalCompositeKey(10L, 100L, 1), new ZuMerkmalCompositeKey(30L, 300L, 3)));
        assertThat(entities).hasSize(2);
        assertThat(entities).extracting(ZuMerkmal::getZeiSeqNr).containsExactly(connection1.getZeiSeqNr(), connection3.getZeiSeqNr());
    }

    @Test
    void findAllIdsAfterUpdateDate_whenCalledWithDate_thenReturnAllAfterDateInclusive() {
        storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(10L).zeiSeqNr(100L).zeiTyp(1).dc(LocalDate.of(2025, 5, 1))));
        final var connection2 = storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(20L).zeiSeqNr(200L).zeiTyp(2).dc(LocalDate.of(2025, 5, 8))));
        final var connection3 = storageHelper.store(zuMerkmalGenerator.generate(b -> b.mrkSeqNr(30L).zeiSeqNr(300L).zeiTyp(3).dc(LocalDate.of(2025, 5, 20))));

        final var ids = adapterUnderTest.findAllIdsCreatedAfter(LocalDate.of(2025, 5, 8));
        assertThat(ids).hasSize(2);
        assertThat(ids).extracting(ZuMerkmalCompositeKey::zeiSeqNr).containsExactly(connection2.getZeiSeqNr(), connection3.getZeiSeqNr());
    }
}