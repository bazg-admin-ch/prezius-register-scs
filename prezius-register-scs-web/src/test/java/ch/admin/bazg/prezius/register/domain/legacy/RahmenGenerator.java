package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class RahmenGenerator {

    public Rahmen generate() {
        return generate(null);
    }

    public Rahmen generate(final Function<Rahmen.RahmenBuilder, Rahmen.RahmenBuilder> decorator) {

        final var inhaber = new Rahmen(
                1L, "Rund",
                "Round", "Rond",
                "Rotondo", "Premium style",
                LocalDate.now(), LocalDate.now()
        );
        if (decorator != null) {
            return decorator.apply(inhaber.toBuilder()).build();
        }
        return inhaber;
    }

}