package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Function;

public class InhaberJnGenerator {

    public InhaberJn generate() {
        return generate(null);
    }

    public InhaberJn generate(final Function<InhaberJn.InhaberJnBuilder, InhaberJn.InhaberJnBuilder> decorator) {
        final LocalDateTime dateTime = LocalDate.of(2015, 5, 16).atTime(8, 30);
        final var inhaberJn = new InhaberJn("notes", dateTime, 145L);

        if (decorator != null) {
            return decorator.apply(inhaberJn.toBuilder()).build();
        }

        return inhaberJn;
    }
}
