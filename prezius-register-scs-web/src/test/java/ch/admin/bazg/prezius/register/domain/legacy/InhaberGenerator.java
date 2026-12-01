package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class InhaberGenerator {

    public Inhaber generate() {
        return generate(null);
    }

    public Inhaber generate(final Function<Inhaber.InhaberBuilder, Inhaber.InhaberBuilder> decorator) {

        final var inhaber = new Inhaber(
                1L, "Rolex",
                "Rue Rue du soleil la Rochette", "1",
                "b", "1234",
                "Genève", "CH",
                "0123456789", "457655444",
                "+410123456789", "office@rolex.ch",
                "f", "John Doe",
                "Watchmaker", "Former street: abc",
                LocalDate.now(), LocalDate.now()
        );
        if (decorator != null) {
            return decorator.apply(inhaber.toBuilder()).build();
        }
        return inhaber;
    }

}