package ch.admin.bazg.prezius.register.domain.persisted.businesspartner;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.function.Function;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class LegacyOwnerGenerator {

    public static LegacyOwner generate() {
        return generate(null);
    }

    public static LegacyOwner generate(final Function<LegacyOwner.LegacyOwnerBuilder, LegacyOwner.LegacyOwnerBuilder> decorator) {

        final var legacyOwner = LegacyOwner.createFromLegacyData(
                34L,
                "Rolex", "Rue Rue du soleil la Rochette",
                "17b", "Apartment 1",
                "1234", "Genève",
                "CH", "0123456789",
                "457655444", "+410123456789",
                "office@rolex.ch", "fr",
                "John Doe", "Watchmaker",
                "Former street: abc", LocalDate.now().minusDays(3), LocalDate.now().minusDays(1));
        if (decorator != null) {
            return decorator.apply(legacyOwner.toBuilder()).build();
        }
        return legacyOwner;
    }
}
