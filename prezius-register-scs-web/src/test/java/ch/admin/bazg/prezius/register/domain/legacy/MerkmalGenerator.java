package ch.admin.bazg.prezius.register.domain.legacy;

import java.time.LocalDate;
import java.util.function.Function;

public class MerkmalGenerator {

    public Merkmal generate() {
        return generate(null);
    }

    public Merkmal generate(final Function<Merkmal.MerkmalBuilder, Merkmal.MerkmalBuilder> decorator) {

        final var inhaber = new Merkmal(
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