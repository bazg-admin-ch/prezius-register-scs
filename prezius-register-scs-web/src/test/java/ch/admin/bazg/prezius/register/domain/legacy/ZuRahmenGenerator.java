package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class ZuRahmenGenerator {

    public ZuRahmen generate() {
        return generate(null);
    }

    public ZuRahmen generate(final Function<ZuRahmen.ZuRahmenBuilder, ZuRahmen.ZuRahmenBuilder> decorator) {
        final LocalDate date = LocalDate.of(2015, 5, 16);
        final var zuRahmen = new ZuRahmen(165, 170, 2, date);

        if (decorator != null) {
            return decorator.apply(zuRahmen.toBuilder()).build();
        }

        return zuRahmen;
    }
}
