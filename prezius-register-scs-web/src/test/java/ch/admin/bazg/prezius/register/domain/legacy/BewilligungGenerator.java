package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class BewilligungGenerator {

    public Bewilligung generate() {
        return generate(null);
    }

    public Bewilligung generate(final Function<Bewilligung.BewilligungBuilder, Bewilligung.BewilligungBuilder> decorator) {

        final var today = LocalDate.now();
        final var bewilligung = new Bewilligung(
                1L, 2 , 345,
                today.minusMonths(1), today.minusDays(15),
                today.minusDays(15), today.minusDays(10),
                today.plusYears(5), today.minusDays(1),
                "Marke",
                LocalDate.now(), LocalDate.now()
        );
        if (decorator != null) {
            return decorator.apply(bewilligung.toBuilder()).build();
        }
        return bewilligung;
    }

}