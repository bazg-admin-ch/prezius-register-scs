package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class ZuMerkmalGenerator {

    public ZuMerkmal generate() {
        return generate(null);
    }

    public ZuMerkmal generate(final Function<ZuMerkmal.ZuMerkmalBuilder, ZuMerkmal.ZuMerkmalBuilder> decorator) {
        final LocalDate date = LocalDate.of(2015, 5, 16);
        final var zuMerkmal = new ZuMerkmal(155, 160, 4, date);

        if (decorator != null) {
            return decorator.apply(zuMerkmal.toBuilder()).build();
        }

        return zuMerkmal;
    }
}
