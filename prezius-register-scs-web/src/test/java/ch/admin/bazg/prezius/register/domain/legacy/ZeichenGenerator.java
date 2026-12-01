package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class ZeichenGenerator {

    public Zeichen generate() {
        return generate(null);
    }

    public Zeichen generate(final Function<Zeichen.ZeichenBuilder, Zeichen.ZeichenBuilder> decorator) {

        final var today = LocalDate.now();
        final var zeichen = new Zeichen(
                1L, 1,
                0, 345,
                "abc", "123",
                Zeichen.ErhabenState.J, today.minusMonths(1),
                today.minusDays(15), today.minusDays(15),
                today.minusDays(10), today.plusYears(5),
                today.minusDays(1), "Marke",
                null, null,
                LocalDate.now(), LocalDate.now()
        );
        if (decorator != null) {
            return decorator.apply(zeichen.toBuilder()).build();
        }
        return zeichen;
    }

}