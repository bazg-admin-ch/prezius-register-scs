package ch.admin.bazg.prezius.register.adapter.out.persistence.legacyoracle.entities;

import ch.admin.bazg.prezius.register.domain.legacy.Shab;

import java.time.LocalDate;
import java.util.function.Function;

public class ShabGenerator {

    public Shab generate() {
        return generate(null);
    }

    public Shab generate(final Function<Shab.ShabBuilder, Shab.ShabBuilder> decorator) {
        final LocalDate date = LocalDate.of(2015, 5, 16);
        final var shab = Shab.builder()
                .seqNr(150)
                .publArt("2")
                .shabDat(date)
                .inhSeqNr(155L)
                .zeiSeqNr(2000L)
                .zeiTyp(1)
                .bewSeqNr(null)
                .zukKmNr(null)
                .bewTyp(null)
                .dm(date)
                .build();
        if (decorator != null) {
            return decorator.apply(shab.toBuilder()).build();
        }

        return shab;
    }
}
